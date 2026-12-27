package org.basaltmc.stratum.mods;

import java.util.ArrayList;
import java.util.List;

/** What a loader adapter read about one mod. */
public final class ModInfo {
    /** A requirement on another mod; {@code accepts} judges the version found. */
    public record Dependency(String id, boolean required, java.util.function.Predicate<String> accepts, String wanted) {}

    public final LoaderAdapter adapter;
    public final ModJar jar;
    public final String id;
    public final String version;
    public final String name;
    public final List<String> provides = new ArrayList<>();
    public final List<Dependency> dependencies = new ArrayList<>();
    public final List<String> mixinConfigs = new ArrayList<>();
    public final List<String> accessFiles = new ArrayList<>();
    /** A client mod: its jar is kept out of the server. */
    public boolean clientOnly;
    /** Whatever the adapter needs again when it loads the mod. */
    public Object metadata;

    public ModInfo(LoaderAdapter adapter, ModJar jar, String id, String version, String name) {
        this.adapter = adapter;
        this.jar = jar;
        this.id = id;
        this.version = version;
        this.name = name;
    }

    @Override
    public String toString() {
        return id + " " + version;
    }
}
