package org.basaltmc.stratum.mods.neoforge;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.UnaryOperator;
import com.google.gson.JsonParser;
import org.basaltmc.stratum.mods.ClassPatches;
import org.basaltmc.stratum.mods.PlatformJar;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

/** The hierarchy NeoForge's game build gives registries, which its own registry classes are compiled against. */
final class Patches {
    private static final String kBase = "net/neoforged/neoforge/registries/BaseMappedRegistry";

    private Patches() {}

    static Map<String, UnaryOperator<byte[]>> all() {
        Map<String, UnaryOperator<byte[]>> patches = new HashMap<>();
        String injected = PlatformJar.text("neoforge-", "META-INF/injected-interfaces.json");
        if (injected != null) {
            JsonParser.parseString(injected).getAsJsonObject().entrySet().forEach(entry -> {
                if (!entry.getKey().startsWith("net/minecraft/client/") && !entry.getKey().startsWith("com/mojang/blaze3d/")) {
                    List<String> added = entry.getValue().getAsJsonArray().asList().stream()
                        .map(name -> name.getAsString().replaceAll("<.*", "")).toList();
                    patches.put(entry.getKey(), ClassPatches.implement(added));
                }
            });
        }
        patches.put("net/minecraft/core/MappedRegistry", ClassPatches.edit(Patches::rebase));
        return patches;
    }

    private static void rebase(ClassNode node) {
        node.superName = kBase;
        if (node.signature != null) {
            node.signature = node.signature.replace("Ljava/lang/Object;L", "L" + kBase + "<TT;>;L");
        }
        for (MethodNode method : node.methods) {
            for (AbstractInsnNode instruction : method.instructions) {
                if (method.name.equals("<init>") && instruction instanceof MethodInsnNode call
                    && call.name.equals("<init>") && call.owner.equals("java/lang/Object")) {
                    call.owner = kBase;
                }
            }
        }
        node.methods.add(empty("validateWrite", "()V"));
        node.methods.add(empty("registerIdMapping", "(Lnet/minecraft/resources/ResourceKey;I)V"));
        node.methods.add(empty("unfreeze", "(Z)V"));
    }

    private static MethodNode empty(String name, String descriptor) {
        MethodNode method = new MethodNode(Opcodes.ACC_PUBLIC, name, descriptor, null, null);
        method.instructions.add(new InsnNode(Opcodes.RETURN));
        method.maxLocals = 3;
        return method;
    }
}
