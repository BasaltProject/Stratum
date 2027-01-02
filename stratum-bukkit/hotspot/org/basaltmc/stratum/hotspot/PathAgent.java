package org.basaltmc.stratum.hotspot;

import java.lang.classfile.ClassFile;
import java.lang.classfile.CodeBuilder;
import java.lang.classfile.CodeElement;
import java.lang.classfile.CodeTransform;
import java.lang.classfile.MethodModel;
import java.lang.classfile.MethodTransform;
import java.lang.classfile.Opcode;
import java.lang.classfile.TypeKind;
import java.lang.constant.ClassDesc;
import java.lang.constant.ConstantDescs;
import java.lang.constant.MethodTypeDesc;
import java.lang.instrument.ClassFileTransformer;
import java.lang.instrument.Instrumentation;
import java.security.ProtectionDomain;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Puts a call to {@link PathHook} at the entry of every java.base method that hands a path to the system. */
public final class PathAgent {
    private static final ClassDesc HOOK = ClassDesc.of("org.basaltmc.stratum.hotspot.PathHook");
    private static final ClassDesc FILE = ClassDesc.of("java.io.File");
    private static final ClassDesc PATH = ClassDesc.of("java.nio.file.Path");
    private static final ClassDesc UNIX_PATH = ClassDesc.of("sun.nio.fs.UnixPath");
    private static final ClassDesc UNIX_FAILURE = ClassDesc.of("sun.nio.fs.UnixException");
    private static final ClassDesc WINDOWS_FAILURE = ClassDesc.of("sun.nio.fs.WindowsException");
    private static final int EACCES = 13;
    private static final int ERROR_ACCESS_DENIED = 5;
    private static final int GENERIC_WRITE = 0x40000000;
    private static final int DELETE = 0x00010000;
    private static final int OPEN_EXISTING = 3;

    private static final boolean WINDOWS = System.getProperty("os.name").startsWith("Windows");

    private enum Kind { FILE_SYSTEM, STREAM, UNIX, WINDOWS, WATCH, SIGNERS }

    /** Classes that every build of the platform must have; missing one means the hook would leak. */
    private static final Map<String, Kind> REQUIRED = WINDOWS
        ? Map.of("java/io/WinNTFileSystem", Kind.FILE_SYSTEM, "java/io/FileInputStream", Kind.STREAM,
            "java/io/FileOutputStream", Kind.STREAM, "java/io/RandomAccessFile", Kind.STREAM,
            "sun/nio/fs/WindowsNativeDispatcher", Kind.WINDOWS)
        : Map.of("java/io/UnixFileSystem", Kind.FILE_SYSTEM, "java/io/FileInputStream", Kind.STREAM,
            "java/io/FileOutputStream", Kind.STREAM, "java/io/RandomAccessFile", Kind.STREAM,
            "sun/nio/fs/UnixNativeDispatcher", Kind.UNIX);
    private static final Map<String, Kind> OPTIONAL = WINDOWS
        ? Map.of("java/lang/ClassLoader", Kind.SIGNERS)
        : Map.of("java/lang/ClassLoader", Kind.SIGNERS,
            "sun/nio/fs/BsdNativeDispatcher", Kind.UNIX, "sun/nio/fs/LinuxWatchService$Poller", Kind.WATCH);

    /** Stratum adds its own classes to these packages of the signed loader jars, which HotSpot refuses. */
    private static final List<String> SHARED_PACKAGES = List.of("net.fabricmc.", "net.minecraftforge.");

    private static final Set<String> FILE_READS = Set.of("canonicalize", "getBooleanAttributes",
        "hasBooleanAttributes", "checkAccess", "getLastModifiedTime", "getLength", "list", "getSpace");
    private static final Set<String> FILE_WRITES = Set.of("setPermission", "createFileExclusively", "delete",
        "createDirectory", "rename", "setLastModifiedTime", "setReadOnly");
    private static final Set<String> UNIX_READS = Set.of("stat2", "readlink", "realpath", "opendir", "statvfs",
        "getmntonname");
    private static final Set<String> WINDOWS_READS = Set.of("FindFirstFile", "FindFirstStream", "GetFileAttributes",
        "GetFileAttributesEx", "GetFileSecurity", "GetVolumePathName", "GetDiskFreeSpaceEx", "GetDiskFreeSpace",
        "GetFullPathName");
    private static final Set<String> WINDOWS_WRITES = Set.of("DeleteFile", "CreateDirectory", "RemoveDirectory",
        "SetFileAttributes", "MoveFileEx", "SetFileSecurity", "CopyFileEx", "CreateSymbolicLink", "CreateHardLink");

    private PathAgent() { }

    /** Never throws: an agent that does takes the whole server process down with it. */
    public static void premain(String arguments, Instrumentation instrumentation) {
        try {
            install(instrumentation);
            PathHook.markReady();
        } catch (Exception | LinkageError failure) {
            failure.printStackTrace();
        }
    }

    private static void install(Instrumentation instrumentation) throws Exception {
        Set<String> done = new HashSet<>();
        Throwable[] failure = new Throwable[1];
        ClassFileTransformer transformer = new ClassFileTransformer() {
            @Override
            public byte[] transform(Module module, ClassLoader loader, String name, Class<?> redefined,
                                    ProtectionDomain domain, byte[] bytes) {
                Kind kind = loader != null || name == null ? null : REQUIRED.getOrDefault(name, OPTIONAL.get(name));
                if (kind == null) {
                    return null;
                }
                try {
                    byte[] rewritten = rewrite(kind, bytes);
                    if (rewritten == null && REQUIRED.containsKey(name)) {
                        throw new IllegalStateException("no method to hook in " + name);
                    }
                    done.add(name);
                    return rewritten;
                } catch (Throwable problem) {
                    failure[0] = problem;
                    return null;
                }
            }
        };
        List<Class<?>> targets = new ArrayList<>();
        for (Map<String, Kind> group : List.of(REQUIRED, OPTIONAL)) {
            for (String name : group.keySet()) {
                try {
                    targets.add(Class.forName(name.replace('/', '.'), false, null));
                } catch (ClassNotFoundException absent) {
                    if (group == REQUIRED) {
                        throw absent;
                    }
                }
            }
        }
        instrumentation.addTransformer(transformer, true);
        try {
            instrumentation.retransformClasses(targets.toArray(Class<?>[]::new));
        } finally {
            instrumentation.removeTransformer(transformer);
        }
        if (failure[0] != null || done.size() != targets.size()) {
            throw new IllegalStateException("could not hook the file access of this Java", failure[0]);
        }
    }

    /** Null when no method takes a path, as in the BSD dispatcher of FreeBSD. */
    static byte[] rewrite(Kind kind, byte[] bytes) {
        ClassFile files = ClassFile.of();
        boolean[] hooked = new boolean[1];
        byte[] rewritten = files.transformClass(files.parse(bytes), (builder, element) -> {
            if (element instanceof MethodModel method && method.code().isPresent() && wanted(kind, method)) {
                hooked[0] = true;
                builder.transformMethod(method, MethodTransform.transformingCode(new EntryHook(kind, method)));
            } else {
                builder.with(element);
            }
        });
        return hooked[0] ? rewritten : null;
    }

    private static boolean wanted(Kind kind, MethodModel method) {
        String name = method.methodName().stringValue();
        return switch (kind) {
            case FILE_SYSTEM -> (FILE_READS.contains(name) || FILE_WRITES.contains(name)) && takes(method, kind);
            case STREAM -> name.equals("open");
            case UNIX -> name.equals("openatSupported") || !name.equals("copyToNativeBuffer") && takes(method, kind);
            case WINDOWS -> (name.equals("CreateFile") || WINDOWS_READS.contains(name) || WINDOWS_WRITES.contains(name))
                && takes(method, kind);
            case WATCH -> name.equals("implRegister");
            case SIGNERS -> name.equals("checkCerts");
        };
    }

    private static boolean takes(MethodModel method, Kind kind) {
        return method.methodTypeSymbol().parameterList().stream().anyMatch(type -> isPath(type, kind));
    }

    private static boolean isPath(ClassDesc type, Kind kind) {
        return switch (kind) {
            case FILE_SYSTEM -> type.equals(FILE) || type.equals(ConstantDescs.CD_String);
            case STREAM, WINDOWS -> type.equals(ConstantDescs.CD_String);
            case UNIX -> type.equals(UNIX_PATH);
            case WATCH -> type.equals(PATH);
            case SIGNERS -> false;
        };
    }

    private record EntryHook(Kind kind, MethodModel method) implements CodeTransform {
        @Override
        public void accept(CodeBuilder code, CodeElement element) {
            if (!closesRelativeOpens()) {
                code.with(element);
            }
        }

        // Relative opens skip the path; without them the JDK uses whole paths everywhere
        private boolean closesRelativeOpens() {
            return method.methodName().equalsString("openatSupported");
        }

        @Override
        public void atStart(CodeBuilder code) {
            if (closesRelativeOpens()) {
                code.iconst_0().ireturn();
                return;
            }
            if (kind == Kind.SIGNERS) {
                skipSharedPackages(code);
                return;
            }
            String name = method.methodName().stringValue();
            MethodTypeDesc type = method.methodTypeSymbol();
            for (int index = 0; index < type.parameterCount(); index++) {
                ClassDesc parameter = type.parameterType(index);
                if (isPath(parameter, kind)) {
                    hookParameter(code, name, type, index, parameter);
                }
            }
        }

        private void skipSharedPackages(CodeBuilder code) {
            for (String prefix : SHARED_PACKAGES) {
                code.aload(code.parameterSlot(0)).loadConstant(prefix)
                    .invokevirtual(ConstantDescs.CD_String, "startsWith",
                        MethodTypeDesc.of(ConstantDescs.CD_boolean, ConstantDescs.CD_String))
                    .ifThen(CodeBuilder::return_);
            }
        }

        private void hookParameter(CodeBuilder code, String name, MethodTypeDesc type, int index, ClassDesc parameter) {
            int slot = code.parameterSlot(index);
            ClassDesc seen = parameter.equals(UNIX_PATH) ? PATH : parameter;
            code.aload(slot);
            pushOperation(code, name);
            code.invokestatic(HOOK, kind == Kind.WINDOWS ? "mapNative" : "map",
                MethodTypeDesc.of(seen, seen, ConstantDescs.CD_int));
            code.dup().ifThen(Opcode.IFNULL, refusal -> {
                refusal.pop();
                refuse(refusal, name, type, slot, parameter);
            });
            if (seen != parameter) {
                code.checkcast(parameter);
            }
            code.astore(slot);
        }

        /** Leaves READ or WRITE on the stack; opens decide it from their flags. */
        private void pushOperation(CodeBuilder code, String name) {
            switch (kind) {
                case FILE_SYSTEM -> {
                    if (name.equals("checkAccess")) {
                        code.iload(code.parameterSlot(1)).iconst_1().ishr().iconst_1().iand();
                    } else {
                        code.loadConstant(FILE_WRITES.contains(name) ? PathHook.WRITE : PathHook.READ);
                    }
                }
                case STREAM -> {
                    ClassDesc owner = method.parent().orElseThrow().thisClass().asSymbol();
                    switch (owner.displayName()) {
                        case "FileInputStream" -> code.iconst_0();
                        case "FileOutputStream" -> code.iconst_1();
                        default -> code.iload(code.parameterSlot(1)).iconst_1().ishr().iconst_1().iand();
                    }
                }
                case UNIX -> {
                    if (name.equals("open")) {
                        // O_WRONLY is 1 and O_RDWR is 2 on every Unix
                        code.iload(code.parameterSlot(1)).iconst_3().iand();
                        nonZero(code);
                    } else if (name.equals("access")) {
                        code.iload(code.parameterSlot(1)).iconst_1().ishr().iconst_1().iand();
                    } else if (name.equals("stat") || name.equals("lstat")) {
                        code.loadConstant(PathHook.ATTRIBUTES);
                    } else {
                        code.loadConstant(UNIX_READS.contains(name) ? PathHook.READ : PathHook.WRITE);
                    }
                }
                case WINDOWS -> {
                    if (name.equals("CreateFile")) {
                        int disposition = method.methodTypeSymbol().parameterType(3).equals(ConstantDescs.CD_long) ? 4 : 3;
                        code.iload(code.parameterSlot(1)).loadConstant(GENERIC_WRITE | DELETE).iand();
                        code.iload(code.parameterSlot(disposition)).loadConstant(OPEN_EXISTING).ixor().ior();
                        nonZero(code);
                    } else {
                        code.loadConstant(WINDOWS_WRITES.contains(name) ? PathHook.WRITE : PathHook.READ);
                    }
                }
                case WATCH, SIGNERS -> code.iconst_0();
            }
        }

        private static void nonZero(CodeBuilder code) {
            code.ifThenElse(Opcode.IFNE, CodeBuilder::iconst_1, CodeBuilder::iconst_0);
        }

        private void refuse(CodeBuilder code, String name, MethodTypeDesc type, int slot, ClassDesc parameter) {
            boolean fileFailure = kind == Kind.STREAM || name.equals("createFileExclusively");
            if (fileFailure) {
                code.aload(slot).invokestatic(HOOK, "refused",
                    MethodTypeDesc.of(ClassDesc.of("java.io.FileNotFoundException"), parameter)).athrow();
            } else if (name.equals("canonicalize")) {
                code.aload(slot).areturn();
            } else if (kind == Kind.WATCH) {
                code.aload(slot).invokestatic(HOOK, "refused",
                    MethodTypeDesc.of(ClassDesc.of("java.nio.file.AccessDeniedException"), PATH)).areturn();
            } else if (kind == Kind.UNIX && (name.equals("stat2") || name.equals("access"))) {
                code.loadConstant(EACCES).ireturn();
            } else if (kind == Kind.UNIX || kind == Kind.WINDOWS) {
                ClassDesc failure = kind == Kind.UNIX ? UNIX_FAILURE : WINDOWS_FAILURE;
                code.new_(failure).dup().loadConstant(kind == Kind.UNIX ? EACCES : ERROR_ACCESS_DENIED)
                    .invokespecial(failure, ConstantDescs.INIT_NAME,
                        MethodTypeDesc.of(ConstantDescs.CD_void, ConstantDescs.CD_int)).athrow();
            } else {
                switch (TypeKind.from(type.returnType())) {
                    case LONG -> code.lconst_0().lreturn();
                    case REFERENCE -> code.aconst_null().areturn();
                    default -> code.iconst_0().ireturn();
                }
            }
        }
    }
}
