package org.basaltmc.stratum.hotspot;

import java.io.File;
import java.io.FileNotFoundException;
import java.nio.file.AccessDeniedException;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.function.BiFunction;

/** What the rewritten file classes of java.base call before they touch the disk. Lives in the boot loader. */
public final class PathHook {
    public static final int READ = 0;
    public static final int WRITE = 1;
    public static final int ATTRIBUTES = 2;

    private static final String LONG_PREFIX = "\\\\?\\";
    private static final ThreadLocal<Boolean> MAPPING = new ThreadLocal<>();

    private static volatile BiFunction<String, Integer, String> mapper;
    private static volatile boolean ready;

    private PathHook() { }

    static void markReady() {
        ready = true;
    }

    /** Takes a function from a path and an operation to the path to use, or null to refuse. False without the agent. */
    public static boolean setPathMapper(BiFunction<String, Integer, String> function) {
        if (ready) {
            mapper = function;
        }
        return ready;
    }

    public static String map(String path, int operation) {
        BiFunction<String, Integer, String> function = mapper;
        if (function == null || path == null || MAPPING.get() != null) {
            return path;
        }
        MAPPING.set(Boolean.TRUE);
        try {
            return function.apply(path, operation);
        } catch (InvalidPathException unusable) {
            return null;
        } finally {
            MAPPING.remove();
        }
    }

    public static File map(File file, int operation) {
        String path = file.getPath();
        String mapped = map(path, operation);
        return mapped == null ? null : mapped.equals(path) ? file : new File(mapped);
    }

    public static Path map(Path path, int operation) {
        String text = path.toString();
        String mapped = map(text, operation);
        return mapped == null ? null : mapped.equals(text) ? path : path.getFileSystem().getPath(mapped);
    }

    /** The form Windows calls take: maybe with the long path prefix, and with a wildcard when it lists a folder. */
    public static String mapNative(String path, int operation) {
        if (mapper == null || path == null) {
            return path;
        }
        String plain = path.startsWith(LONG_PREFIX + "UNC\\") ? "\\\\" + path.substring(8)
            : path.startsWith(LONG_PREFIX) ? path.substring(4) : path;
        boolean listing = plain.endsWith("*");
        String mapped = map(listing ? plain.substring(0, plain.length() - 1) : plain, operation);
        if (mapped == null) {
            return null;
        }
        String result = !listing ? mapped : mapped.endsWith("\\") ? mapped + "*" : mapped + "\\*";
        return result.length() < 248 || result.startsWith("\\\\") ? result : LONG_PREFIX + result;
    }

    public static FileNotFoundException refused(String path) {
        return new FileNotFoundException(path + " (Permission denied)");
    }

    public static AccessDeniedException refused(Path path) {
        return new AccessDeniedException(path.toString());
    }
}
