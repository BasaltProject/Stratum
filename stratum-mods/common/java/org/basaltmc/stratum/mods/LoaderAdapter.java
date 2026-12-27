package org.basaltmc.stratum.mods;

import java.nio.file.Path;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.function.UnaryOperator;

/** One mod loader (Fabric, NeoForge, Forge). Implementations are found with ServiceLoader. */
public interface LoaderAdapter {
    /** The folder-independent id of the loader, such as {@code fabric}. */
    String id();

    /** Loaders are tried in this order when a jar carries metadata for several. */
    int priority();

    /** Ids this loader provides without any jar, such as the loader itself, with their versions. */
    java.util.Map<String, String> platform();

    /** The mods {@code jar} declares for this loader, or an empty list when it is not one of its jars. */
    List<ModInfo> read(ModJar jar) throws IOException;

    /** Paths of the jars nested inside {@code jar}. */
    List<String> nestedJars(ModJar jar) throws IOException;

    /** Library jars the loader adds itself because the mods present need them (such as Fabric API). */
    default List<java.nio.file.Path> builtins(List<ModInfo> mods) {
        return List.of();
    }

    /** Whether {@code mod}'s mixins may be applied; a loader's own API jars rely on vanilla method bodies. */
    default boolean appliesMixins(ModInfo mod) {
        return true;
    }

    /** The access transformers the loader's own jar applies to the game. */
    default List<String> platformAccess() {
        return List.of();
    }

    /** Changes the loader's own build of the game makes to platform classes, by internal name. */
    default Map<String, UnaryOperator<byte[]>> platformPatches() {
        return Map.of();
    }

    /** Runs before any mixin is applied, for what mixin plugins may ask about. */
    default void prepare(List<ModInfo> mods, Path gameDirectory) {}

    /** Constructs the mods, in dependency order, and returns what receives the server's events. */
    ServerHooks load(List<ModInfo> mods, java.nio.file.Path gameDirectory);
}
