package org.basaltmc.stratum.mods;

import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.InnerClassNode;
import org.objectweb.asm.tree.MethodNode;

/** Fabric access wideners and class tweakers, and NeoForge or Forge access transformers. */
final class AccessWidening {
    /** Class to the member names to open; "" stands for the class itself and "*" for every member. */
    private final Map<String, Set<String>> wanted = new HashMap<>();

    void read(String text) {
        for (String raw : text.split("\n")) {
            int comment = raw.indexOf('#');
            String line = (comment < 0 ? raw : raw.substring(0, comment)).trim();
            if (line.isEmpty()) {
                continue;
            }
            String[] parts = line.split("\\s+");
            String action = parts[0].startsWith("transitive-") ? parts[0].substring("transitive-".length()) : parts[0];
            if (action.equals("accessible") || action.equals("extendable") || action.equals("mutable")) {
                if (parts.length >= 3) {
                    add(parts[2], parts[1].equals("class") || parts.length < 4 ? "" : parts[3]);
                }
            } else if (action.startsWith("public") || action.startsWith("protected")
                || action.startsWith("default")) {
                if (parts.length >= 2) {
                    String member = parts.length < 3 ? "" : parts[2];
                    int descriptor = member.indexOf('(');
                    add(parts[1].replace('.', '/'),
                        member.startsWith("*") ? "*" : descriptor < 0 ? member : member.substring(0, descriptor));
                }
            }
        }
    }

    private void add(String type, String member) {
        Set<String> members = wanted.computeIfAbsent(type, ignored -> new HashSet<>());
        members.add(member);
        members.add("");
    }

    private final Set<String> optional = new HashSet<>();

    /** A loader's own list names all of vanilla, so what Basalt does not have is not worth a warning. */
    void readPlatform(String text) {
        Set<String> before = new HashSet<>(wanted.keySet());
        read(text);
        wanted.keySet().stream().filter(type -> !before.contains(type)).forEach(optional::add);
    }

    void apply(Overlay overlay) throws IOException {
        for (Map.Entry<String, Set<String>> entry : wanted.entrySet()) {
            byte[] bytes = Overlay.bytesOf(entry.getKey());
            if (bytes == null && (entry.getKey().startsWith("net/minecraft/client/")
                || entry.getKey().startsWith("com/mojang/blaze3d/"))) {
                continue;
            }
            if (bytes == null && optional.contains(entry.getKey())) {
                continue;
            }
            if (bytes == null) {
                ModLog.warn("An access widener names a class Basalt does not have: " + entry.getKey());
                continue;
            }
            ClassNode node = new ClassNode();
            new ClassReader(bytes).accept(node, 0);
            Set<String> members = entry.getValue();
            node.access = open(node.access, true);
            for (InnerClassNode inner : node.innerClasses) {
                if (inner.name.equals(node.name)) {
                    inner.access = open(inner.access, true);
                }
            }
            for (FieldNode field : node.fields) {
                if (members.contains(field.name) || members.contains("*")) {
                    field.access = open(field.access, (field.access & Opcodes.ACC_STATIC) == 0);
                }
            }
            for (MethodNode method : node.methods) {
                if (members.contains(method.name) || members.contains("*")) {
                    method.access = open(method.access, true);
                }
            }
            ClassWriter writer = new ClassWriter(0);
            node.accept(writer);
            overlay.write(entry.getKey(), writer.toByteArray());
        }
    }

    private static int open(int access, boolean dropFinal) {
        int opened = access & ~(Opcodes.ACC_PRIVATE | Opcodes.ACC_PROTECTED) | Opcodes.ACC_PUBLIC;
        return dropFinal ? opened & ~Opcodes.ACC_FINAL : opened;
    }
}
