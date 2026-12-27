package org.basaltmc.stratum.mods;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.List;
import java.util.zip.ZipEntry;

/**
 * The folder that leads the class path: the classes of every mod, plus the platform classes mixins and access
 * wideners changed. It is filled before any of them is first loaded.
 */
final class Overlay {
    private static final List<String> kReserved = List.of("java/", "net/minecraft/", "com/mojang/", "org/bukkit/",
        "net/fabricmc/loader/", "net/neoforged/", "net/minecraftforge/", "org/spongepowered/", "org/objectweb/",
        "org/basaltmc/");

    private final Path root;

    Overlay(Path root) throws IOException {
        this.root = root;
        clear();
        Files.createDirectories(root);
    }

    private void clear() throws IOException {
        if (!Files.isDirectory(root)) {
            return;
        }
        Files.walkFileTree(root, new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attributes) throws IOException {
                Files.delete(file);
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult postVisitDirectory(Path folder, IOException failure) throws IOException {
                if (!folder.equals(root)) {
                    Files.delete(folder);
                }
                return FileVisitResult.CONTINUE;
            }
        });
    }

    void merge(ModJar jar) throws IOException {
        for (String name : jar.entries()) {
            if (name.startsWith("META-INF/versions/") || name.endsWith("module-info.class") || signature(name)
                || name.equals("META-INF/MANIFEST.MF") || name.startsWith("META-INF/jars/")
                || name.startsWith("META-INF/jarjar/") || name.endsWith(".class") && (reserved(name) || provided(name))) {
                continue;
            }
            Path target = root.resolve(name).normalize();
            if (!target.startsWith(root)) {
                throw new IOException(jar.fileName() + " has an entry that leaves its folder: " + name);
            }
            boolean service = name.startsWith("META-INF/services/");
            if (Files.exists(target) && !service) {
                continue;
            }
            Files.createDirectories(target.getParent());
            ZipEntry entry = jar.zip().getEntry(name);
            try (InputStream in = jar.zip().getInputStream(entry);
                OutputStream out = Files.newOutputStream(target, StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
                in.transferTo(out);
                if (service) {
                    out.write('\n');
                }
            }
        }
    }

    /** A class the server already ships stays the server's, including the ones that stand in for a loader's. */
    private static boolean provided(String name) {
        return ClassLoader.getSystemClassLoader().getResource(name) != null;
    }

    private static boolean reserved(String name) {
        return kReserved.stream().anyMatch(name::startsWith);
    }

    private static boolean signature(String name) {
        return name.startsWith("META-INF/") && (name.endsWith(".SF") || name.endsWith(".RSA") || name.endsWith(".DSA"));
    }

    void write(String internalName, byte[] bytes) throws IOException {
        Path target = root.resolve(internalName + ".class");
        Files.createDirectories(target.getParent());
        Files.write(target, bytes);
    }

    /** The class as the class path currently has it, or null. */
    static byte[] bytesOf(String internalName) throws IOException {
        try (InputStream in = ClassLoader.getSystemClassLoader().getResourceAsStream(internalName + ".class")) {
            return in == null ? null : in.readAllBytes();
        }
    }
}
