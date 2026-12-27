package org.basaltmc.stratum.mods;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.jar.Manifest;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/** One jar on disk, either dropped in mods/ or extracted from another jar. */
public final class ModJar implements AutoCloseable {
    private final Path path;
    private final ZipFile zip;
    private final ModJar parent;

    ModJar(Path path, ModJar parent) throws IOException {
        this.path = path;
        this.zip = new ZipFile(path.toFile());
        this.parent = parent;
    }

    public Path path() {
        return path;
    }

    public ModJar parent() {
        return parent;
    }

    public String fileName() {
        return path.getFileName().toString();
    }

    ZipFile zip() {
        return zip;
    }

    public boolean has(String entry) {
        return zip.getEntry(entry) != null;
    }

    public byte[] read(String entry) throws IOException {
        ZipEntry found = zip.getEntry(entry);
        if (found == null) {
            return null;
        }
        try (InputStream in = zip.getInputStream(found)) {
            return in.readAllBytes();
        }
    }

    public String text(String entry) throws IOException {
        byte[] bytes = read(entry);
        return bytes == null ? null : new String(bytes, StandardCharsets.UTF_8);
    }

    public Manifest manifest() throws IOException {
        byte[] bytes = read("META-INF/MANIFEST.MF");
        return bytes == null ? new Manifest() : new Manifest(new java.io.ByteArrayInputStream(bytes));
    }

    public List<String> entries() {
        List<String> names = new ArrayList<>();
        zip.stream().filter(entry -> !entry.isDirectory()).forEach(entry -> names.add(entry.getName()));
        return names;
    }

    ModJar extract(String entry, Path into) throws IOException {
        ZipEntry found = zip.getEntry(entry);
        if (found == null) {
            throw new IOException(fileName() + " declares a nested jar it does not contain: " + entry);
        }
        Path target = into.resolve(Integer.toHexString((path + "!" + entry).hashCode()) + "-"
            + entry.substring(entry.lastIndexOf('/') + 1));
        Files.createDirectories(into);
        try (InputStream in = zip.getInputStream(found)) {
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        }
        return new ModJar(target, this);
    }

    @Override
    public void close() throws IOException {
        zip.close();
    }
}
