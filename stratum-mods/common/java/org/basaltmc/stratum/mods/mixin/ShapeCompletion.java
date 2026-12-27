package org.basaltmc.stratum.mods.mixin;

import java.util.List;
import java.util.function.Function;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

/**
 * Basalt's classes keep vanilla's API but not all of its private members. A mixin naming one that is missing would be
 * refused together with every other mixin of that class, so the member is added first: fields start empty and
 * methods report that Basalt does not have them.
 */
final class ShapeCompletion {
    private static final String kShadow = "Lorg/spongepowered/asm/mixin/Shadow;";
    private static final String kAccessor = "Lorg/spongepowered/asm/mixin/gen/Accessor;";
    private static final String kInvoker = "Lorg/spongepowered/asm/mixin/gen/Invoker;";

    private ShapeCompletion() {}

    static byte[] complete(byte[] target, List<ClassNode> mixins, Function<String, ClassNode> parents) {
        ClassNode node = new ClassNode();
        new ClassReader(target).accept(node, 0);
        if ((node.access & Opcodes.ACC_INTERFACE) != 0) {
            return target;
        }
        boolean changed = false;
        for (ClassNode mixin : mixins) {
            for (FieldNode field : mixin.fields) {
                if (annotation(field.visibleAnnotations, field.invisibleAnnotations, kShadow) != null) {
                    changed |= field(node, parents, field.name, field.desc, field.access);
                }
            }
            for (MethodNode method : mixin.methods) {
                if (annotation(method.visibleAnnotations, method.invisibleAnnotations, kShadow) != null) {
                    changed |= method(node, parents, method.name, method.desc, method.access);
                }
                AnnotationNode accessor = annotation(method.visibleAnnotations, method.invisibleAnnotations, kAccessor);
                if (accessor != null) {
                    Type type = Type.getMethodType(method.desc);
                    Type value = type.getArgumentTypes().length == 0 ? type.getReturnType() : type.getArgumentTypes()[0];
                    changed |= field(node, parents, named(accessor, method.name, "get", "set", "is"),
                        value.getDescriptor(), method.access);
                }
                AnnotationNode invoker = annotation(method.visibleAnnotations, method.invisibleAnnotations, kInvoker);
                if (invoker != null) {
                    String name = named(invoker, method.name, "call", "invoke", "new", "create");
                    if (!name.startsWith("<") && !(method.name.startsWith("new") || method.name.startsWith("create"))) {
                        changed |= method(node, parents, name, method.desc, method.access);
                    }
                }
            }
        }
        if (!changed) {
            return target;
        }
        ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        node.accept(writer);
        return writer.toByteArray();
    }

    private static boolean field(ClassNode node, Function<String, ClassNode> parents, String name, String desc,
        int access) {
        for (ClassNode at = node; at != null; at = parents.apply(at.superName)) {
            if (at.fields.stream().anyMatch(field -> field.name.equals(name) && field.desc.equals(desc))) {
                return false;
            }
        }
        node.fields.add(new FieldNode(Opcodes.ACC_PRIVATE | access & Opcodes.ACC_STATIC, name, desc, null, null));
        return true;
    }

    private static boolean method(ClassNode node, Function<String, ClassNode> parents, String name, String desc,
        int access) {
        for (ClassNode at = node; at != null; at = parents.apply(at.superName)) {
            if (at.methods.stream().anyMatch(method -> method.name.equals(name) && method.desc.equals(desc))) {
                return false;
            }
        }
        MethodNode missing = new MethodNode(Opcodes.ACC_PUBLIC | access & Opcodes.ACC_STATIC, name, desc, null, null);
        String error = "java/lang/UnsupportedOperationException";
        missing.instructions.add(new org.objectweb.asm.tree.TypeInsnNode(Opcodes.NEW, error));
        missing.instructions.add(new org.objectweb.asm.tree.InsnNode(Opcodes.DUP));
        missing.instructions.add(new org.objectweb.asm.tree.LdcInsnNode(node.name.replace('/', '.') + "#" + name
            + " is not implemented by Basalt"));
        missing.instructions.add(
            new MethodInsnNode(Opcodes.INVOKESPECIAL, error, "<init>", "(Ljava/lang/String;)V", false));
        missing.instructions.add(new org.objectweb.asm.tree.InsnNode(Opcodes.ATHROW));
        node.methods.add(missing);
        return true;
    }

    private static AnnotationNode annotation(List<AnnotationNode> visible, List<AnnotationNode> invisible,
        String descriptor) {
        for (List<AnnotationNode> list : java.util.Arrays.asList(visible, invisible)) {
            if (list != null) {
                for (AnnotationNode present : list) {
                    if (present.desc.equals(descriptor)) {
                        return present;
                    }
                }
            }
        }
        return null;
    }

    private static String named(AnnotationNode annotation, String method, String... prefixes) {
        if (annotation.values != null) {
            for (int at = 0; at < annotation.values.size(); at += 2) {
                if (annotation.values.get(at).equals("value")) {
                    String value = (String) annotation.values.get(at + 1);
                    int descriptor = value.indexOf('(');
                    return descriptor < 0 ? value : value.substring(0, descriptor);
                }
            }
        }
        for (String prefix : prefixes) {
            if (method.startsWith(prefix) && method.length() > prefix.length()) {
                String rest = method.substring(prefix.length());
                boolean constant = rest.equals(rest.toUpperCase(java.util.Locale.ROOT));
                return constant ? rest : Character.toLowerCase(rest.charAt(0)) + rest.substring(1);
            }
        }
        return method;
    }
}
