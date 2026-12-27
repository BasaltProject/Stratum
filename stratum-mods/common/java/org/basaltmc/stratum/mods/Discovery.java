package org.basaltmc.stratum.mods;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Reads every jar of the mods folder, nested ones included. */
final class Discovery {
    final List<ModInfo> mods = new ArrayList<>();
    /** Every jar whose classes join the class path, mods and plain libraries alike. */
    final List<ModJar> jars = new ArrayList<>();
    private final List<LoaderAdapter> adapters;
    private final Path work;

    Discovery(List<LoaderAdapter> adapters, Path work) {
        this.adapters = adapters;
        this.work = work;
    }

    void scan(File folder) throws IOException {
        File[] files = folder.listFiles((dir, name) -> name.endsWith(".jar"));
        if (files == null) {
            return;
        }
        java.util.Arrays.sort(files);
        List<ModJar> top = new ArrayList<>();
        for (File file : files) {
            try {
                top.add(new ModJar(file.toPath(), null));
            } catch (IOException broken) {
                ModLog.error(file.getName() + " is not a readable jar", broken);
            }
        }
        List<LoaderAdapter> order = preference(top);
        for (ModJar jar : top) {
            add(jar, order);
        }
        for (LoaderAdapter adapter : order) {
            for (Path builtin : adapter.builtins(List.copyOf(mods))) {
                add(new ModJar(builtin, null), List.of(adapter));
            }
        }
        deduplicate();
    }

    /** A jar built for several loaders runs under the one most of the other jars use. */
    private List<LoaderAdapter> preference(List<ModJar> top) throws IOException {
        Map<LoaderAdapter, Integer> exclusive = new LinkedHashMap<>();
        for (ModJar jar : top) {
            List<LoaderAdapter> claiming = new ArrayList<>();
            for (LoaderAdapter adapter : adapters) {
                if (!adapter.read(jar).isEmpty()) {
                    claiming.add(adapter);
                }
            }
            if (claiming.size() == 1) {
                exclusive.merge(claiming.get(0), 1, Integer::sum);
            }
        }
        List<LoaderAdapter> order = new ArrayList<>(adapters);
        order.sort(Comparator.<LoaderAdapter>comparingInt(adapter -> -exclusive.getOrDefault(adapter, 0))
            .thenComparingInt(LoaderAdapter::priority));
        return order;
    }

    private void add(ModJar jar, List<LoaderAdapter> order) throws IOException {
        LoaderAdapter owner = null;
        for (LoaderAdapter adapter : order) {
            List<ModInfo> found = adapter.read(jar);
            if (!found.isEmpty()) {
                mods.addAll(found);
                owner = adapter;
                break;
            }
        }
        if (owner == null && jar.parent() == null && !carriesLibraries(jar, order)) {
            ModLog.warn(jar.fileName() + " carries no mod metadata for any supported loader, so it is ignored");
            return;
        }
        jars.add(jar);
        for (LoaderAdapter adapter : owner == null ? order : List.of(owner)) {
            List<String> nested = adapter.nestedJars(jar);
            for (String entry : nested) {
                add(jar.extract(entry, work.resolve("nested")), order);
            }
            if (!nested.isEmpty()) {
                break;
            }
        }
    }

    private static boolean carriesLibraries(ModJar jar, List<LoaderAdapter> order) throws IOException {
        for (LoaderAdapter adapter : order) {
            if (!adapter.nestedJars(jar).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private void deduplicate() {
        Map<String, ModInfo> chosen = new LinkedHashMap<>();
        for (ModInfo mod : mods) {
            String key = mod.adapter.id() + ':' + mod.id;
            ModInfo other = chosen.get(key);
            if (other == null || Versions.compare(mod.version, other.version) > 0) {
                chosen.put(key, mod);
            }
            if (other != null && mod.jar.parent() == null && other.jar.parent() == null) {
                ModLog.warn("Mod " + mod.id + " is present twice (" + other.jar.fileName() + ", " + mod.jar.fileName()
                    + "); using the newer one");
            }
        }
        for (ModInfo dropped : mods) {
            if (!chosen.containsValue(dropped)) {
                jars.remove(dropped.jar);
            }
        }
        mods.clear();
        mods.addAll(chosen.values());
    }
}
