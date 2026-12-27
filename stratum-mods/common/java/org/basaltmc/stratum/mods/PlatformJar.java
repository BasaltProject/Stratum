package org.basaltmc.stratum.mods;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/** Reads a file out of one library on the class path, where several jars may carry the same name. */
public final class PlatformJar {
    private PlatformJar() {}

    /** The text of {@code entry} in the jar whose name starts with {@code prefix}, or null. */
    public static String text(String prefix, String entry) {
        for (String path : System.getProperty("java.class.path").split(File.pathSeparator)) {
            if (!new File(path).getName().startsWith(prefix) || !path.endsWith(".jar")) {
                continue;
            }
            try (ZipFile zip = new ZipFile(path)) {
                ZipEntry found = zip.getEntry(entry);
                if (found != null) {
                    try (InputStream in = zip.getInputStream(found)) {
                        return new String(in.readAllBytes(), StandardCharsets.UTF_8);
                    }
                }
            } catch (IOException failure) {
                ModLog.error(path + " could not be read", failure);
            }
        }
        return null;
    }
}
