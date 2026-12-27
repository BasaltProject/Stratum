package org.basaltmc.stratum.mods.fabric;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.DedicatedServerModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.Version;
import net.fabricmc.loader.api.VersionParsingException;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;
import net.fabricmc.loader.api.metadata.ModDependency;
import net.fabricmc.loader.impl.FabricLoaderImpl;
import net.fabricmc.loader.impl.metadata.DependencyOverrides;
import net.fabricmc.loader.impl.metadata.LoaderModMetadata;
import net.fabricmc.loader.impl.metadata.ModMetadataParser;
import net.fabricmc.loader.impl.metadata.VersionOverrides;
import org.basaltmc.stratum.mods.LoaderAdapter;
import org.basaltmc.stratum.mods.ModInfo;
import org.basaltmc.stratum.mods.ModJar;
import org.basaltmc.stratum.mods.ModLog;
import org.basaltmc.stratum.mods.ModRuntime;
import org.basaltmc.stratum.mods.ServerHooks;

public final class FabricAdapter implements LoaderAdapter {
    private static final String kDescriptor = "fabric.mod.json";

    @Override
    public String id() {
        return "fabric";
    }

    @Override
    public int priority() {
        return 0;
    }

    @Override
    public Map<String, String> platform() {
        return Map.of("fabricloader", FabricLoaderImpl.VERSION, "fabric-loader", FabricLoaderImpl.VERSION,
            "mixinextras", "0.5.5");
    }

    private static LoaderModMetadata parse(String json, String where) throws IOException {
        try {
            return ModMetadataParser.parseMetadata(new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8)), where,
                List.of(), new VersionOverrides(), new DependencyOverrides(Path.of("config").toAbsolutePath()), false);
        } catch (Exception failure) {
            throw new IOException(where + " has an invalid " + kDescriptor, failure);
        }
    }

    @Override
    public List<ModInfo> read(ModJar jar) throws IOException {
        String json = jar.text(kDescriptor);
        if (json == null) {
            return List.of();
        }
        LoaderModMetadata metadata = parse(json, jar.fileName());
        ModInfo mod = new ModInfo(this, jar, metadata.getId(), metadata.getVersion().getFriendlyString(),
            metadata.getName());
        mod.metadata = metadata;
        mod.clientOnly = !metadata.loadsInEnvironment(EnvType.SERVER);
        mod.provides.addAll(metadata.getProvides());
        mod.mixinConfigs.addAll(metadata.getMixinConfigs(EnvType.SERVER));
        if (metadata.getClassTweaker() != null) {
            mod.accessFiles.add(metadata.getClassTweaker());
        }
        for (ModDependency dependency : metadata.getDependencies()) {
            if (dependency.getKind() != ModDependency.Kind.DEPENDS) {
                continue;
            }
            mod.dependencies.add(new ModInfo.Dependency(dependency.getModId(), true, found -> {
                try {
                    return dependency.matches(Version.parse(found));
                } catch (VersionParsingException invalid) {
                    return true;
                }
            }, dependency.getVersionRequirements().toString()));
        }
        return List.of(mod);
    }

    @Override
    public List<String> nestedJars(ModJar jar) throws IOException {
        String json = jar.text(kDescriptor);
        return json == null ? List.of()
            : parse(json, jar.fileName()).getJars().stream().map(nested -> nested.getFile()).toList();
    }

    @Override
    public List<Path> builtins(List<ModInfo> mods) {
        boolean fabric = mods.stream().anyMatch(mod -> mod.adapter == this);
        if (!fabric || mods.stream().anyMatch(mod -> mod.id.equals("fabric-api"))) {
            return List.of();
        }
        for (String entry : System.getProperty("java.class.path").split(File.pathSeparator)) {
            if (new File(entry).getName().startsWith("fabric-api-")) {
                return List.of(Path.of(entry));
            }
        }
        ModLog.warn("The Fabric API jar is not available");
        return List.of();
    }

    /** Fabric API's mixins reach inside vanilla method bodies; Basalt raises its events itself instead. */
    @Override
    public boolean appliesMixins(ModInfo mod) {
        return !mod.id.equals("fabric-api") && !mod.id.matches("fabric-.*-v\\d+");
    }

    private final Map<ModJar, FabricContainer> byJar = new HashMap<>();

    /** Containers exist before mixins run, because mixin plugins ask the loader about their own mod. */
    @Override
    public void prepare(List<ModInfo> mods, Path gameDirectory) {
        FabricLoaderImpl loader = FabricLoaderImpl.INSTANCE;
        loader.gameDirectory = gameDirectory;
        try {
            builtin(loader, "minecraft", ModRuntime.minecraftVersion(), "Minecraft");
            builtin(loader, "fabricloader", FabricLoaderImpl.VERSION, "Fabric Loader");
            builtin(loader, "java", String.valueOf(Runtime.version().feature()), "Java");
        } catch (IOException failure) {
            throw new java.io.UncheckedIOException(failure);
        }
        List<ModInfo> ordered = new ArrayList<>(mods);
        for (ModInfo mod : ordered) {
            FabricContainer container = new FabricContainer((LoaderModMetadata) mod.metadata, mod.jar.path());
            byJar.put(mod.jar, container);
            loader.containers.put(mod.id, container);
            for (String provided : mod.provides) {
                loader.containers.putIfAbsent(provided, container);
            }
        }
        for (ModInfo mod : ordered) {
            FabricContainer container = byJar.get(mod.jar);
            container.parent = mod.jar.parent() == null ? null : byJar.get(mod.jar.parent());
            if (container.parent != null) {
                container.parent.children.add(container);
            }
        }
    }

    @Override
    public ServerHooks load(List<ModInfo> ordered, Path gameDirectory) {
        FabricLoaderImpl loader = FabricLoaderImpl.INSTANCE;
        for (ModInfo mod : ordered) {
            LoaderModMetadata metadata = (LoaderModMetadata) mod.metadata;
            metadata.getLanguageAdapterDefinitions().forEach((name, type) -> {
                try {
                    loader.entrypoints.adapter(name, type);
                } catch (ReflectiveOperationException failure) {
                    ModLog.error("Language adapter " + name + " of " + mod.id + " could not be created", failure);
                }
            });
        }
        for (ModInfo mod : ordered) {
            LoaderModMetadata metadata = (LoaderModMetadata) mod.metadata;
            for (String key : metadata.getEntrypointKeys()) {
                for (var entrypoint : metadata.getEntrypoints(key)) {
                    loader.entrypoints.add(byJar.get(mod.jar), key, entrypoint.getAdapter(), entrypoint.getValue());
                }
            }
        }
        invoke("preLaunch", PreLaunchEntrypoint.class, PreLaunchEntrypoint::onPreLaunch);
        invoke("main", ModInitializer.class, ModInitializer::onInitialize);
        invoke("server", DedicatedServerModInitializer.class, DedicatedServerModInitializer::onInitializeServer);
        return new FabricHooks();
    }

    private static <T> void invoke(String key, Class<T> type, java.util.function.Consumer<T> call) {
        for (var entrypoint : FabricLoaderImpl.INSTANCE.getEntrypointContainers(key, type)) {
            try {
                call.accept(entrypoint.getEntrypoint());
            } catch (Throwable failure) {
                ModLog.error("Mod " + entrypoint.getProvider().getMetadata().getId() + " failed to initialize", failure);
            }
        }
    }

    private static void builtin(FabricLoaderImpl loader, String id, String version, String name) throws IOException {
        LoaderModMetadata metadata = parse(
            "{\"schemaVersion\":1,\"id\":\"" + id + "\",\"version\":\"" + version + "\",\"name\":\"" + name + "\"}", id);
        loader.containers.put(id, new FabricContainer(metadata, null));
    }
}
