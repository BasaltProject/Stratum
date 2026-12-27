package org.basaltmc.stratum.mods;

import com.electronwill.nightconfig.core.UnmodifiableConfig;
import com.electronwill.nightconfig.toml.TomlParser;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** The {@code mods.toml} family NeoForge and Forge describe their jars with. */
public final class FmlDescriptor {
    private FmlDescriptor() {}

    public static List<ModInfo> read(LoaderAdapter adapter, ModJar jar, String file) throws IOException {
        String text = jar.text(file);
        if (text == null) {
            return List.of();
        }
        UnmodifiableConfig root;
        try {
            root = new TomlParser().parse(text);
        } catch (RuntimeException invalid) {
            throw new IOException(jar.fileName() + " has an invalid " + file, invalid);
        }
        List<ModInfo> mods = new ArrayList<>();
        for (UnmodifiableConfig entry : tables(root, List.of("mods"))) {
            String id = string(entry, "modId", null);
            if (id == null) {
                throw new IOException(jar.fileName() + " declares a mod without modId");
            }
            String version = string(entry, "version", "1");
            if (version.equals("${file.jarVersion}")) {
                String implementation = jar.manifest().getMainAttributes().getValue("Implementation-Version");
                version = implementation == null ? "0" : implementation;
            }
            ModInfo mod = new ModInfo(adapter, jar, id, version, string(entry, "displayName", id));
            mod.metadata = entry;
            for (UnmodifiableConfig dependency : tables(root, List.of("dependencies", id))) {
                String side = string(dependency, "side", "BOTH");
                String type = string(dependency, "type", null);
                boolean required = type == null ? Boolean.TRUE.equals(dependency.get("mandatory"))
                    : type.equalsIgnoreCase("required");
                String range = string(dependency, "versionRange", "");
                mod.dependencies.add(new ModInfo.Dependency(string(dependency, "modId", ""),
                    required && !side.equalsIgnoreCase("CLIENT"), found -> Versions.inRange(found, range), range));
            }
            mods.add(mod);
        }
        if (!mods.isEmpty()) {
            ModInfo first = mods.get(0);
            for (UnmodifiableConfig mixin : tables(root, List.of("mixins"))) {
                first.mixinConfigs.add(string(mixin, "config", ""));
            }
            String declared = jar.manifest().getMainAttributes().getValue("MixinConfigs");
            if (declared != null && first.mixinConfigs.isEmpty()) {
                for (String config : declared.split(",")) {
                    if (!config.isBlank() && !first.mixinConfigs.contains(config.trim())) {
                        first.mixinConfigs.add(config.trim());
                    }
                }
            }
            for (UnmodifiableConfig transformer : tables(root, List.of("accessTransformers"))) {
                first.accessFiles.add(string(transformer, "file", ""));
            }
            if (first.accessFiles.isEmpty() && jar.has("META-INF/accesstransformer.cfg")) {
                first.accessFiles.add("META-INF/accesstransformer.cfg");
            }
        }
        return mods;
    }

    /** The paths listed by the jar-in-jar index. */
    public static List<String> nestedJars(ModJar jar) throws IOException {
        String json = jar.text("META-INF/jarjar/metadata.json");
        if (json == null) {
            return List.of();
        }
        List<String> paths = new ArrayList<>();
        for (var entry : com.google.gson.JsonParser.parseString(json).getAsJsonObject().getAsJsonArray("jars")) {
            paths.add(entry.getAsJsonObject().get("path").getAsString());
        }
        return paths;
    }

    private static List<UnmodifiableConfig> tables(UnmodifiableConfig root, List<String> path) {
        Object value = root.get(path);
        List<UnmodifiableConfig> tables = new ArrayList<>();
        if (value instanceof List<?> list) {
            for (Object element : list) {
                if (element instanceof UnmodifiableConfig table) {
                    tables.add(table);
                }
            }
        }
        return tables;
    }

    private static String string(UnmodifiableConfig table, String key, String fallback) {
        Object value = table.get(List.of(key));
        return value == null ? fallback : value.toString();
    }
}
