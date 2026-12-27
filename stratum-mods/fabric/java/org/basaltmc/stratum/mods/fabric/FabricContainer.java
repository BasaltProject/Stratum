package org.basaltmc.stratum.mods.fabric;

import java.io.IOException;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.metadata.ModMetadata;
import net.fabricmc.loader.api.metadata.ModOrigin;

final class FabricContainer implements ModContainer {
    private final ModMetadata metadata;
    private final Path jar;
    private FileSystem files;
    FabricContainer parent;
    final List<ModContainer> children = new ArrayList<>();

    FabricContainer(ModMetadata metadata, Path jar) {
        this.metadata = metadata;
        this.jar = jar;
    }

    @Override
    public ModMetadata getMetadata() {
        return metadata;
    }

    @Override
    public synchronized List<Path> getRootPaths() {
        if (jar == null) {
            return List.of();
        }
        try {
            if (files == null) {
                files = FileSystems.newFileSystem(jar);
            }
        } catch (IOException failure) {
            throw new java.io.UncheckedIOException(failure);
        }
        return List.of(files.getPath("/"));
    }

    @Override
    public ModOrigin getOrigin() {
        return new ModOrigin() {
            @Override
            public Kind getKind() {
                return jar == null ? Kind.UNKNOWN : parent == null ? Kind.PATH : Kind.NESTED;
            }

            @Override
            public List<Path> getPaths() {
                return parent == null && jar != null ? List.of(jar) : List.of();
            }

            @Override
            public String getParentModId() {
                return parent == null ? null : parent.metadata.getId();
            }

            @Override
            public String getParentSubLocation() {
                return parent == null || jar == null ? null : jar.getFileName().toString();
            }
        };
    }

    @Override
    public Optional<ModContainer> getContainingMod() {
        return Optional.ofNullable(parent);
    }

    @Override
    public Collection<ModContainer> getContainedMods() {
        return children;
    }

    @Override
    @Deprecated
    public Path getRootPath() {
        return getRootPaths().isEmpty() ? Path.of("") : getRootPaths().get(0);
    }

    @Override
    @Deprecated
    public Path getPath(String file) {
        return getRootPath().resolve(file);
    }

    @Override
    public String toString() {
        return metadata.getId() + " " + metadata.getVersion().getFriendlyString();
    }
}
