package org.basaltmc.stratum.mods.mixin;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.basaltmc.stratum.mods.ModLog;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.launch.platform.container.ContainerHandleVirtual;
import org.spongepowered.asm.launch.platform.container.IContainerHandle;
import org.spongepowered.asm.logging.ILogger;
import org.spongepowered.asm.logging.Level;
import org.spongepowered.asm.logging.LoggerAdapterAbstract;
import org.spongepowered.asm.mixin.transformer.IMixinTransformer;
import org.spongepowered.asm.mixin.transformer.IMixinTransformerFactory;
import org.spongepowered.asm.service.IClassBytecodeProvider;
import org.spongepowered.asm.service.IClassProvider;
import org.spongepowered.asm.service.IClassTracker;
import org.spongepowered.asm.service.IMixinAuditTrail;
import org.spongepowered.asm.service.IMixinInternal;
import org.spongepowered.asm.service.ITransformerProvider;
import org.spongepowered.asm.service.MixinServiceAbstract;

/** Lets Mixin read classes from the class path; transformation happens ahead of loading, not on the fly. */
public final class BasaltMixinService extends MixinServiceAbstract implements IClassProvider, IClassBytecodeProvider {
    private static IMixinTransformerFactory factory;

    private static final Set<String> strippedPackages = new HashSet<>();

    static void stripInjectors(String mixinPackage) {
        if (!mixinPackage.isEmpty()) {
            strippedPackages.add(mixinPackage);
        }
    }

    private static boolean injects(List<AnnotationNode> annotations) {
        return annotations != null && annotations.stream().anyMatch(annotation ->
            annotation.desc.startsWith("Lorg/spongepowered/asm/mixin/injection/")
                || annotation.desc.startsWith("Lcom/llamalad7/mixinextras/injector/")
                || annotation.desc.equals("Lorg/spongepowered/asm/mixin/Overwrite;"));
    }

    private static boolean overwrites(List<AnnotationNode> annotations) {
        return annotations != null && annotations.stream()
            .anyMatch(annotation -> annotation.desc.equals("Lorg/spongepowered/asm/mixin/Overwrite;"));
    }

    private static boolean createsRegistryEvents(ClassNode mixin) {
        return mixin.invisibleAnnotations != null && mixin.invisibleAnnotations.stream().anyMatch(annotation ->
            annotation.desc.equals("Lorg/spongepowered/asm/mixin/Mixin;") && annotation.values != null
                && annotation.values.toString().contains("net/minecraft/core/MappedRegistry;"));
    }

    private static boolean intoConstructor(List<AnnotationNode> annotations) {
        if (annotations == null) {
            return false;
        }
        return annotations.stream().anyMatch(annotation -> {
            int at = annotation.values == null ? -1 : annotation.values.indexOf("method");
            return at >= 0 && annotation.values.get(at + 1) instanceof List<?> targets && !targets.isEmpty()
                && targets.stream().allMatch(target -> target.toString().startsWith("<init>"));
        });
    }

    /** An injection point Basalt's version of a method lacks must not take the rest of the class with it. */
    private static void optionalInjections(ClassNode node) {
        for (var method : node.methods) {
            for (List<AnnotationNode> list : java.util.Arrays.asList(method.visibleAnnotations,
                method.invisibleAnnotations)) {
                if (list == null) {
                    continue;
                }
                for (AnnotationNode annotation : list) {
                    if (!injects(List.of(annotation)) || annotation.desc.endsWith("/Overwrite;")) {
                        continue;
                    }
                    if (annotation.values == null) {
                        annotation.values = new java.util.ArrayList<>();
                    }
                    int at = annotation.values.indexOf("require");
                    if (at < 0) {
                        annotation.values.add("require");
                        annotation.values.add(0);
                    } else {
                        annotation.values.set(at + 1, 0);
                    }
                }
            }
        }
    }

    static IMixinTransformer createTransformer() {
        if (factory == null) {
            throw new IllegalStateException("Mixin never offered its transformer");
        }
        return factory.createTransformer();
    }

    @Override
    public String getName() {
        return "Basalt";
    }

    @Override
    public boolean isValid() {
        return true;
    }

    @Override
    public void offer(IMixinInternal internal) {
        if (internal instanceof IMixinTransformerFactory offered) {
            factory = offered;
        }
        super.offer(internal);
    }

    @Override
    public IClassProvider getClassProvider() {
        return this;
    }

    @Override
    public IClassBytecodeProvider getBytecodeProvider() {
        return this;
    }

    @Override
    public ITransformerProvider getTransformerProvider() {
        return null;
    }

    @Override
    public IClassTracker getClassTracker() {
        return null;
    }

    @Override
    public IMixinAuditTrail getAuditTrail() {
        return null;
    }

    @Override
    public org.spongepowered.asm.service.IFeatureValidator getFeatureValidator() {
        return null;
    }

    @Override
    public org.spongepowered.asm.service.IAdviceProvider getAdviceProvider() {
        return null;
    }

    @Override
    public Collection<String> getPlatformAgents() {
        return List.of("org.spongepowered.asm.launch.platform.MixinPlatformAgentDefault");
    }

    @Override
    public IContainerHandle getPrimaryContainer() {
        return new ContainerHandleVirtual("basalt");
    }

    @Override
    public InputStream getResourceAsStream(String name) {
        return ClassLoader.getSystemClassLoader().getResourceAsStream(name);
    }

    @Override
    public URL[] getClassPath() {
        return new URL[0];
    }

    @Override
    public Class<?> findClass(String name) throws ClassNotFoundException {
        return Class.forName(name, true, ClassLoader.getSystemClassLoader());
    }

    @Override
    public Class<?> findClass(String name, boolean initialize) throws ClassNotFoundException {
        return Class.forName(name, initialize, ClassLoader.getSystemClassLoader());
    }

    @Override
    public Class<?> findAgentClass(String name, boolean initialize) throws ClassNotFoundException {
        return findClass(name, initialize);
    }

    @Override
    public ClassNode getClassNode(String name) throws ClassNotFoundException, IOException {
        return getClassNode(name, true);
    }

    @Override
    public ClassNode getClassNode(String name, boolean runTransformers) throws ClassNotFoundException, IOException {
        return getClassNode(name, runTransformers, 0);
    }

    @Override
    public ClassNode getClassNode(String name, boolean runTransformers, int flags)
        throws ClassNotFoundException, IOException {
        try (InputStream in = getResourceAsStream(name.replace('.', '/') + ".class")) {
            if (in == null) {
                throw new ClassNotFoundException(name);
            }
            ClassNode node = new ClassNode();
            new ClassReader(in).accept(node, flags);
            if (strippedPackages.stream().anyMatch(node.name::startsWith)) {
                // Registry events are created by an injection into the registry constructor, so that one stays.
                node.methods.removeIf(method -> (injects(method.visibleAnnotations)
                    || injects(method.invisibleAnnotations)) && !(createsRegistryEvents(node) && (intoConstructor(method.visibleAnnotations)
                    || intoConstructor(method.invisibleAnnotations))));
            }
            // Basalt's method bodies are its own, so a replacement written against vanilla's would break them.
            node.methods.removeIf(method -> overwrites(method.visibleAnnotations)
                || overwrites(method.invisibleAnnotations));
            optionalInjections(node);
            return node;
        }
    }

    @Override
    protected ILogger createLogger(String name) {
        return new LoggerAdapterAbstract(name) {
            @Override
            public String getType() {
                return "Basalt";
            }

            @Override
            public void catching(Level level, Throwable failure) {
                log(level, "Mixin failure", failure);
            }

            @Override
            public <T extends Throwable> T throwing(T failure) {
                return failure;
            }

            @Override
            public void log(Level level, String message, Object... arguments) {
                Object last = arguments.length == 0 ? null : arguments[arguments.length - 1];
                log(level, format(message, arguments), last instanceof Throwable failure ? failure : null);
            }

            @Override
            public void log(Level level, String message, Throwable failure) {
                if (level == Level.ERROR || level == Level.FATAL) {
                    ModLog.warn(failure == null ? message : message + " (" + failure.getMessage() + ")");
                }
            }

            private String format(String message, Object[] arguments) {
                String text = message;
                for (Object argument : arguments) {
                    int at = text.indexOf("{}");
                    if (at < 0) {
                        break;
                    }
                    text = text.substring(0, at) + argument + text.substring(at + 2);
                }
                return text;
            }
        };
    }
}
