package org.basaltmc.stratum.mods;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;

/** Finds annotated classes in a jar without loading any of them. */
public final class Annotations {
    /** A class carrying the annotation, with the values written on it; enum values arrive as their constant names. */
    public record Found(String className, Map<String, Object> values) {}

    private Annotations() {}

    public static List<Found> find(ModJar jar, String annotation) throws IOException {
        String descriptor = "L" + annotation.replace('.', '/') + ";";
        List<Found> found = new ArrayList<>();
        for (String entry : jar.entries()) {
            if (!entry.endsWith(".class") || entry.startsWith("META-INF/")) {
                continue;
            }
            ClassNode node = new ClassNode();
            new ClassReader(jar.read(entry)).accept(node, ClassReader.SKIP_CODE);
            if (node.visibleAnnotations == null) {
                continue;
            }
            for (AnnotationNode present : node.visibleAnnotations) {
                if (!present.desc.equals(descriptor)) {
                    continue;
                }
                Map<String, Object> values = new java.util.HashMap<>();
                for (int at = 0; present.values != null && at < present.values.size(); at += 2) {
                    values.put((String) present.values.get(at), plain(present.values.get(at + 1)));
                }
                found.add(new Found(node.name.replace('/', '.'), values));
            }
        }
        return found;
    }

    private static Object plain(Object value) {
        if (value instanceof String[] constant) {
            return constant[1];
        }
        return value instanceof List<?> list ? list.stream().map(Annotations::plain).toList() : value;
    }
}
