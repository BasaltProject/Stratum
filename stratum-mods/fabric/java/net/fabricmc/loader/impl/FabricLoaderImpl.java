package net.fabricmc.loader.impl;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.MappingResolver;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.ObjectShare;
import net.fabricmc.loader.api.entrypoint.EntrypointContainer;
import org.basaltmc.stratum.mods.fabric.Entrypoints;

/**
 * Basalt's stand-in for the loader class behind {@code FabricLoader.getInstance()}. It precedes the official jar on the
 * class path, so the public API reaches Basalt's mod list.
 */
public final class FabricLoaderImpl implements FabricLoader {
    public static final FabricLoaderImpl INSTANCE = new FabricLoaderImpl();
    public static final String VERSION = "0.20.1";

    public final Map<String, ModContainer> containers = new LinkedHashMap<>();
    public final Entrypoints entrypoints = new Entrypoints();
    private final ObjectShare share = new Share();
    public Path gameDirectory = Path.of("").toAbsolutePath();
    public Object game;

    private FabricLoaderImpl() {}

    @Override
    public <T> List<T> getEntrypoints(String key, Class<T> type) {
        return getEntrypointContainers(key, type).stream().map(EntrypointContainer::getEntrypoint).toList();
    }

    @Override
    public <T> List<EntrypointContainer<T>> getEntrypointContainers(String key, Class<T> type) {
        return entrypoints.get(key, type);
    }

    @Override
    public <T> void invokeEntrypoints(String key, Class<T> type, Consumer<? super T> invoker) {
        RuntimeException failed = null;
        for (EntrypointContainer<T> container : getEntrypointContainers(key, type)) {
            try {
                invoker.accept(container.getEntrypoint());
            } catch (Throwable failure) {
                if (failed == null) {
                    failed = new RuntimeException("Could not execute entrypoint '" + key + "'");
                }
                failed.addSuppressed(failure);
            }
        }
        if (failed != null) {
            throw failed;
        }
    }

    @Override
    public ObjectShare getObjectShare() {
        return share;
    }

    @Override
    public MappingResolver getMappingResolver() {
        return new MappingResolver() {
            @Override
            public Collection<String> getNamespaces() {
                return List.of("official");
            }

            @Override
            public String getCurrentRuntimeNamespace() {
                return "official";
            }

            @Override
            public String mapClassName(String namespace, String name) {
                return name;
            }

            @Override
            public String unmapClassName(String namespace, String name) {
                return name;
            }

            @Override
            public String mapFieldName(String namespace, String owner, String name, String descriptor) {
                return name;
            }

            @Override
            public String mapMethodName(String namespace, String owner, String name, String descriptor) {
                return name;
            }
        };
    }

    @Override
    public Optional<ModContainer> getModContainer(String id) {
        return Optional.ofNullable(containers.get(id));
    }

    @Override
    public Collection<ModContainer> getAllMods() {
        return new ArrayList<>(new java.util.LinkedHashSet<>(containers.values()));
    }

    @Override
    public boolean isModLoaded(String id) {
        return containers.containsKey(id);
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        return false;
    }

    @Override
    public EnvType getEnvironmentType() {
        return EnvType.SERVER;
    }

    @Override
    public String getRawGameVersion() {
        return org.basaltmc.stratum.mods.ModRuntime.minecraftVersion();
    }

    @Override
    public Object getGameInstance() {
        return game;
    }

    @Override
    public Path getGameDir() {
        return gameDirectory;
    }

    @Override
    @Deprecated
    public File getGameDirectory() {
        return gameDirectory.toFile();
    }

    @Override
    public Path getConfigDir() {
        Path config = gameDirectory.resolve("config");
        try {
            Files.createDirectories(config);
        } catch (java.io.IOException failure) {
            throw new java.io.UncheckedIOException(failure);
        }
        return config;
    }

    @Override
    @Deprecated
    public File getConfigDirectory() {
        return getConfigDir().toFile();
    }

    @Override
    public String[] getLaunchArguments(boolean sanitize) {
        return new String[0];
    }

    private static final class Share implements ObjectShare {
        private final Map<String, Object> values = new java.util.concurrent.ConcurrentHashMap<>();
        private final Map<String, List<java.util.function.BiConsumer<String, Object>>> waiting = new java.util.HashMap<>();

        @Override
        public Object get(String key) {
            return values.get(key);
        }

        @Override
        public synchronized void whenAvailable(String key, java.util.function.BiConsumer<String, Object> consumer) {
            Object value = values.get(key);
            if (value != null) {
                consumer.accept(key, value);
            } else {
                waiting.computeIfAbsent(key, ignored -> new ArrayList<>()).add(consumer);
            }
        }

        @Override
        public synchronized Object put(String key, Object value) {
            Object previous = values.put(key, value);
            List<java.util.function.BiConsumer<String, Object>> consumers = waiting.remove(key);
            if (consumers != null) {
                consumers.forEach(consumer -> consumer.accept(key, value));
            }
            return previous;
        }

        @Override
        public Object putIfAbsent(String key, Object value) {
            Object previous = values.get(key);
            return previous != null ? previous : put(key, value);
        }

        @Override
        public Object remove(String key) {
            return values.remove(key);
        }
    }
}
