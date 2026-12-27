package org.basaltmc.stratum.mods;

import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.ServiceLoader;

/**
 * Loads the mods of the mods folder. {@link #prepare} must run before any server class is initialised, since it
 * writes the class path entry the mods and their changes to those classes are read from.
 */
public final class ModRuntime {
    /** The class path entry the native host puts first; see Overlay. */
    public static final String kOverlay = ".basalt/mods/classes";
    private static final String kMinecraftVersion = "26.4.1";

    private static final List<ModInfo> loaded = new ArrayList<>();
    private static final List<ServerHooks> hooks = new ArrayList<>();
    private static final Map<LoaderAdapter, List<ModInfo>> byLoader = new LinkedHashMap<>();

    private ModRuntime() {}

    public static boolean active() {
        return !byLoader.isEmpty();
    }

    public static List<ModInfo> mods() {
        return List.copyOf(loaded);
    }

    static List<ServerHooks> hooks() {
        return hooks;
    }

    public static String minecraftVersion() {
        return kMinecraftVersion;
    }

    public static void prepare() {
        File folder = new File("mods");
        String[] jars = folder.list((dir, name) -> name.endsWith(".jar"));
        if (jars == null || jars.length == 0) {
            return;
        }
        try {
            List<LoaderAdapter> adapters = new ArrayList<>();
            ServiceLoader.load(LoaderAdapter.class, ModRuntime.class.getClassLoader()).forEach(adapters::add);
            adapters.sort(Comparator.comparingInt(LoaderAdapter::priority));
            Path work = Path.of(".basalt/mods").toAbsolutePath();
            Overlay overlay = new Overlay(Path.of(kOverlay).toAbsolutePath());
            Discovery discovery = new Discovery(adapters, work);
            discovery.scan(folder);

            Map<String, String> platform = new java.util.HashMap<>();
            platform.put("minecraft", kMinecraftVersion);
            platform.put("java", String.valueOf(Runtime.version().feature()));
            for (LoaderAdapter adapter : adapters) {
                platform.putAll(adapter.platform());
            }
            List<ModInfo> ordered = Resolver.resolve(discovery.mods.stream().filter(mod -> !mod.clientOnly).toList(), platform);
            for (ModInfo mod : ordered) {
                byLoader.computeIfAbsent(mod.adapter, ignored -> new ArrayList<>()).add(mod);
            }
            loaded.addAll(ordered);

            java.util.Set<ModJar> dropped = new java.util.HashSet<>();
            discovery.mods.stream().filter(mod -> !ordered.contains(mod)).forEach(mod -> dropped.add(mod.jar));
            ordered.forEach(mod -> dropped.remove(mod.jar));
            for (ModJar jar : discovery.jars) {
                if (!dropped.contains(jar)) {
                    overlay.merge(jar);
                }
            }

            AccessWidening widening = new AccessWidening();
            List<String> mixins = new ArrayList<>();
            java.util.Set<String> structural = new java.util.HashSet<>();
            for (ModInfo mod : ordered) {
                for (String file : mod.accessFiles) {
                    String text = mod.jar.text(file);
                    if (text != null) {
                        widening.read(text);
                    }
                }
                mixins.addAll(mod.mixinConfigs);
                if (!mod.adapter.appliesMixins(mod)) {
                    structural.addAll(mod.mixinConfigs);
                }
            }
            byLoader.keySet().forEach(adapter -> adapter.platformAccess().forEach(widening::readPlatform));
            widening.apply(overlay);
            for (LoaderAdapter adapter : byLoader.keySet()) {
                for (var patch : adapter.platformPatches().entrySet()) {
                    byte[] original = Overlay.bytesOf(patch.getKey());
                    if (original != null) {
                        overlay.write(patch.getKey(), patch.getValue().apply(original));
                    }
                }
            }
            byLoader.forEach((adapter, mods) -> adapter.prepare(List.copyOf(mods), Path.of("").toAbsolutePath()));
            org.basaltmc.stratum.mods.mixin.MixinPass.run(mixins, structural, (name, bytes) -> {
                try {
                    overlay.write(name, bytes);
                } catch (java.io.IOException failure) {
                    throw new java.io.UncheckedIOException(failure);
                }
            });
        } catch (Throwable failure) {
            ModLog.error("Mods could not be prepared", failure);
        }
    }

    public static void load() {
        for (Map.Entry<LoaderAdapter, List<ModInfo>> entry : byLoader.entrySet()) {
            List<ModInfo> mods = entry.getValue();
            ModLog.info("Loading " + mods.size() + " " + entry.getKey().id() + " mod(s): "
                + String.join(", ", mods.stream().map(ModInfo::toString).toList()));
            try {
                hooks.add(entry.getKey().load(List.copyOf(mods), Path.of("").toAbsolutePath()));
            } catch (Throwable failure) {
                ModLog.error("The " + entry.getKey().id() + " loader failed", failure);
            }
        }
    }

    /** Runs one forwarding step on every loader; a mod that throws is logged and does not stop the server. */
    static void each(java.util.function.Consumer<ServerHooks> step) {
        for (ServerHooks hook : hooks) {
            try {
                step.accept(hook);
            } catch (Throwable failure) {
                ModLog.error("A mod failed while handling a server event", failure);
            }
        }
    }

    /** Like {@link #each}, false once any loader cancels. */
    static boolean allow(java.util.function.Predicate<ServerHooks> step) {
        boolean[] allowed = {true};
        each(hook -> allowed[0] &= step.test(hook));
        return allowed[0];
    }
}
