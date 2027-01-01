package org.basaltmc.stratum.mods.mixin;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import org.basaltmc.stratum.mods.ModLog;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.launch.MixinBootstrap;
import org.spongepowered.asm.mixin.MixinEnvironment;
import org.spongepowered.asm.mixin.Mixins;
import org.spongepowered.asm.mixin.extensibility.IMixinConfig;
import org.spongepowered.asm.mixin.extensibility.IMixinErrorHandler;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.mixin.transformer.IMixinTransformer;

/** Applies every registered mixin to its targets before the server loads them. */
public final class MixinPass {
    /** A mixin that does not fit Basalt's classes is skipped instead of stopping the server. */
    public static final class Lenient implements IMixinErrorHandler {
        private static final List<String> skipped = new ArrayList<>();

        @Override
        public ErrorAction onPrepareError(IMixinConfig config, Throwable failure, IMixinInfo mixin, ErrorAction action) {
            return skip(mixin, failure);
        }

        @Override
        public ErrorAction onApplyError(String target, Throwable failure, IMixinInfo mixin, ErrorAction action) {
            return skip(mixin, failure);
        }

        private static ErrorAction skip(IMixinInfo mixin, Throwable failure) {
            skipped.add((mixin == null ? "?" : mixin.getClassName()) + ": " + rootCause(failure));
            return ErrorAction.NONE;
        }
    }

    private MixinPass() {}

    /** {@code structural} configs only contribute interfaces, accessors and members, never injections. */
    public static void run(List<String> configs, Set<String> structural, BiConsumer<String, byte[]> sink)
        throws Exception {
        if (configs.isEmpty()) {
            return;
        }
        System.setProperty("mixin.env.disableRefMap", "false");
        MixinBootstrap.init();
        MixinEnvironment.getDefaultEnvironment().setSide(MixinEnvironment.Side.SERVER);
        Mixins.registerErrorHandlerClass(Lenient.class.getName());
        Map<String, List<ClassNode>> targets = new LinkedHashMap<>();
        for (String config : configs) {
            try {
                targetsOf(config, targets);
                if (structural.contains(config)) {
                    BasaltMixinService.stripInjectors(packageOf(config));
                }
                Mixins.addConfiguration(config);
            } catch (Exception broken) {
                ModLog.error("Mixin config " + config + " could not be read", broken);
            }
        }
        var phase = MixinEnvironment.class.getDeclaredMethod("gotoPhase", MixinEnvironment.Phase.class);
        phase.setAccessible(true);
        phase.invoke(null, MixinEnvironment.Phase.INIT);
        phase.invoke(null, MixinEnvironment.Phase.DEFAULT);
        IMixinTransformer transformer = BasaltMixinService.createTransformer();
        com.llamalad7.mixinextras.MixinExtrasBootstrap.init();
        MixinEnvironment environment = MixinEnvironment.getCurrentEnvironment();
        int applied = 0;
        for (var wanted : targets.entrySet()) {
            String target = wanted.getKey();
            byte[] original = bytes(target.replace('.', '/') + ".class");
            if (original == null) {
                continue;
            }
            try {
                byte[] shaped = ShapeCompletion.complete(original, wanted.getValue(), MixinPass::node);
                byte[] changed = transformer.transformClass(environment, target.replace('/', '.'), shaped);
                if (changed != null && changed != original) {
                    sink.accept(target.replace('.', '/'), acyclic(changed));
                    applied++;
                }
            } catch (Throwable failure) {
                ModLog.error("Mixins of " + target + " do not fit this server and were skipped", failure);
            }
        }
        mixinInterfaces(transformer, environment, targets, sink);
        ModLog.info("Mixins changed " + applied + " of " + targets.size() + " targeted classes"
            + (Lenient.skipped.isEmpty() ? "" : "; " + Lenient.skipped.size() + " do not fit and were skipped"));
        for (String skipped : Lenient.skipped) {
            ModLog.info("Skipped mixin " + skipped);
        }
    }

    /**
     * Targets may inherit from a mixin interface, so it has to be public; a static accessor is implemented by
     * rewriting the interface itself, which callers invoke directly.
     */
    private static void mixinInterfaces(IMixinTransformer transformer, MixinEnvironment environment,
        Map<String, List<ClassNode>> targets, BiConsumer<String, byte[]> sink) throws IOException {
        Set<String> done = new LinkedHashSet<>();
        for (List<ClassNode> mixins : targets.values()) {
            for (ClassNode mixin : mixins) {
                if ((mixin.access & Opcodes.ACC_INTERFACE) == 0 || !done.add(mixin.name)) {
                    continue;
                }
                byte[] original = bytes(mixin.name + ".class");
                if (original == null) {
                    continue;
                }
                byte[] changed = original;
                if (node(mixin.name).methods.stream().anyMatch(method ->
                    (method.access & Opcodes.ACC_STATIC) != 0 && !method.name.startsWith("<"))) {
                    try {
                        byte[] accessor =
                            transformer.transformClass(environment, mixin.name.replace('/', '.'), original);
                        changed = accessor == null ? original : accessor;
                    } catch (Throwable failure) {
                        Lenient.skipped.add(mixin.name.replace('/', '.') + ": " + rootCause(failure));
                    }
                }
                changed = published(changed);
                if (changed != original) {
                    sink.accept(mixin.name, changed);
                }
            }
        }
    }

    private static byte[] published(byte[] bytes) {
        ClassReader reader = new ClassReader(bytes);
        if ((reader.getAccess() & Opcodes.ACC_PUBLIC) != 0) {
            return bytes;
        }
        ClassNode node = new ClassNode();
        reader.accept(node, 0);
        node.access |= Opcodes.ACC_PUBLIC;
        org.objectweb.asm.ClassWriter writer = new org.objectweb.asm.ClassWriter(0);
        node.accept(writer);
        return writer.toByteArray();
    }

    /**
     * A mixin left with no methods once its injections are stripped passes for an accessor mixin, so its interface
     * target would inherit from it, and it from the target: loading such a pair never ends.
     */
    private static byte[] acyclic(byte[] bytes) {
        ClassNode target = new ClassNode();
        new ClassReader(bytes).accept(target, 0);
        boolean cyclic = (target.access & Opcodes.ACC_INTERFACE) != 0 && target.interfaces.removeIf(name -> {
            ClassNode parent = node(name);
            return parent != null && parent.interfaces.contains(target.name);
        });
        if (!cyclic) {
            return bytes;
        }
        org.objectweb.asm.ClassWriter writer = new org.objectweb.asm.ClassWriter(0);
        target.accept(writer);
        return writer.toByteArray();
    }

    private static ClassNode node(String name) {
        try {
            byte[] bytes = name == null || name.startsWith("java/") ? null : bytes(name + ".class");
            if (bytes == null) {
                return null;
            }
            ClassNode node = new ClassNode();
            new ClassReader(bytes).accept(node, ClassReader.SKIP_CODE);
            return node;
        } catch (IOException unreadable) {
            return null;
        }
    }

    private static String rootCause(Throwable failure) {
        Throwable cause = failure;
        while (cause.getCause() != null && cause.getCause() != cause) {
            cause = cause.getCause();
        }
        return String.valueOf(cause.getMessage()).lines().findFirst().orElse(cause.getClass().getSimpleName());
    }

    private static byte[] bytes(String resource) throws IOException {
        try (InputStream in = ClassLoader.getSystemClassLoader().getResourceAsStream(resource)) {
            return in == null ? null : in.readAllBytes();
        }
    }

    private static String packageOf(String config) throws IOException {
        var root = com.google.gson.JsonParser.parseReader(lenient(bytes(config))).getAsJsonObject();
        return root.has("package") ? root.get("package").getAsString().replace('.', '/') + "/" : "";
    }

    /** The mixins of a config by the class they target, read from annotations so nothing is loaded. */
    private static void targetsOf(String config, Map<String, List<ClassNode>> targets) throws IOException {
        byte[] json = bytes(config);
        if (json == null) {
            throw new IOException("missing from its jar");
        }
        var root = com.google.gson.JsonParser.parseReader(lenient(json)).getAsJsonObject();
        String prefix = root.has("package") ? root.get("package").getAsString().replace('.', '/') + "/" : "";
        for (String list : new String[] {"mixins", "server"}) {
            if (!root.has(list)) {
                continue;
            }
            for (var name : root.getAsJsonArray(list)) {
                byte[] mixin = bytes(prefix + name.getAsString().replace('.', '/') + ".class");
                if (mixin == null) {
                    continue;
                }
                ClassNode node = new ClassNode();
                new ClassReader(mixin).accept(node, ClassReader.SKIP_CODE);
                if (node.invisibleAnnotations == null) {
                    continue;
                }
                for (AnnotationNode annotation : node.invisibleAnnotations) {
                    if (!annotation.desc.equals("Lorg/spongepowered/asm/mixin/Mixin;") || annotation.values == null) {
                        continue;
                    }
                    for (int at = 0; at < annotation.values.size(); at += 2) {
                        String key = (String) annotation.values.get(at);
                        if (key.equals("value") || key.equals("targets")) {
                            for (Object value : (List<?>) annotation.values.get(at + 1)) {
                                String target = value instanceof Type type ? type.getInternalName()
                                    : value.toString().replace('.', '/');
                                targets.computeIfAbsent(target, ignored -> new ArrayList<>()).add(node);
                            }
                        }
                    }
                }
            }
        }
    }

    private static com.google.gson.stream.JsonReader lenient(byte[] json) {
        var reader = new com.google.gson.stream.JsonReader(
            new java.io.StringReader(new String(json, java.nio.charset.StandardCharsets.UTF_8)));
        reader.setLenient(true);
        return reader;
    }
}
