package org.basaltmc.stratum.mods;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Drops mods whose requirements are not met and orders the rest so dependencies load first. */
final class Resolver {
    private Resolver() {}

    static List<ModInfo> resolve(List<ModInfo> mods, Map<String, String> platform) {
        List<ModInfo> alive = new ArrayList<>(mods);
        Map<String, String> present;
        boolean changed;
        do {
            present = new HashMap<>(platform);
            for (ModInfo mod : alive) {
                present.put(mod.id, mod.version);
                for (String provided : mod.provides) {
                    present.putIfAbsent(provided, mod.version);
                }
            }
            changed = false;
            for (ModInfo mod : List.copyOf(alive)) {
                for (ModInfo.Dependency dependency : mod.dependencies) {
                    if (!dependency.required()) {
                        continue;
                    }
                    String found = present.get(dependency.id());
                    if (found == null || !dependency.accepts().test(found)) {
                        ModLog.error("Mod " + mod.id + " needs " + dependency.id() + " " + dependency.wanted() + ", "
                            + (found == null ? "which is missing" : "but " + found + " is present")
                            + "; it was not loaded", null);
                        alive.remove(mod);
                        changed = true;
                        break;
                    }
                }
            }
        } while (changed);
        Map<String, ModInfo> byId = new HashMap<>();
        for (ModInfo mod : alive) {
            byId.put(mod.id, mod);
            for (String provided : mod.provides) {
                byId.putIfAbsent(provided, mod);
            }
        }
        List<ModInfo> ordered = new ArrayList<>();
        java.util.Set<ModInfo> visited = new java.util.HashSet<>();
        for (ModInfo mod : alive) {
            visit(mod, byId, visited, ordered);
        }
        return ordered;
    }

    private static void visit(ModInfo mod, Map<String, ModInfo> byId, java.util.Set<ModInfo> visited,
        List<ModInfo> ordered) {
        if (!visited.add(mod)) {
            return;
        }
        for (ModInfo.Dependency dependency : mod.dependencies) {
            ModInfo needed = byId.get(dependency.id());
            if (needed != null) {
                visit(needed, byId, visited, ordered);
            }
        }
        ordered.add(mod);
    }
}
