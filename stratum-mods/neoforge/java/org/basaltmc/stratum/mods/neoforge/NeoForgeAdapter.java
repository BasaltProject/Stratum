package org.basaltmc.stratum.mods.neoforge;

import java.io.IOException;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.DeferredWorkQueue;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.config.ConfigTracker;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.IModBusEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLConstructModEvent;
import net.neoforged.fml.event.lifecycle.FMLDedicatedServerSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.neoforged.fml.event.lifecycle.InterModEnqueueEvent;
import net.neoforged.fml.event.lifecycle.InterModProcessEvent;
import net.neoforged.fml.event.lifecycle.ParallelDispatchEvent;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import org.basaltmc.stratum.mods.Annotations;
import org.basaltmc.stratum.mods.FmlDescriptor;
import org.basaltmc.stratum.mods.LoaderAdapter;
import org.basaltmc.stratum.mods.ModInfo;
import org.basaltmc.stratum.mods.PlatformJar;
import org.basaltmc.stratum.mods.ModJar;
import org.basaltmc.stratum.mods.ModLog;
import org.basaltmc.stratum.mods.ServerHooks;

public final class NeoForgeAdapter implements LoaderAdapter {
    private static final String kDescriptor = "META-INF/neoforge.mods.toml";

    @Override
    public String id() {
        return "neoforge";
    }

    @Override
    public int priority() {
        return 1;
    }

    @Override
    public Map<String, String> platform() {
        return Map.of("neoforge", "26.4.1.7-beta", "fml", "13.0.5", "javafml", "13", "mixinextras", "0.5.5");
    }

    @Override
    public List<ModInfo> read(ModJar jar) throws IOException {
        return FmlDescriptor.read(this, jar, kDescriptor);
    }

    @Override
    public List<String> nestedJars(ModJar jar) throws IOException {
        return FmlDescriptor.nestedJars(jar);
    }

    @Override
    public List<String> platformAccess() {
        return java.util.stream.Stream.of("accesstransformer.cfg", "accesstransformergenerated.cfg")
            .map(name -> PlatformJar.text("neoforge-", "META-INF/" + name)).filter(java.util.Objects::nonNull).toList();
    }

    @Override
    public Map<String, java.util.function.UnaryOperator<byte[]>> platformPatches() {
        return Patches.all();
    }

    /** Set up before mixins run: their plugins read the loader's state. */
    @Override
    public void prepare(List<ModInfo> mods, Path gameDirectory) {
        try {
            Fml.install(gameDirectory, mods);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("The NeoForge loader could not be set up", failure);
        }
    }

    @Override
    public ServerHooks load(List<ModInfo> mods, Path gameDirectory) {
        NeoForge.EVENT_BUS.start();
        List<Container> containers = new ArrayList<>();
        Map<Container, ModInfo> infos = new java.util.HashMap<>();
        for (ModInfo mod : mods) {
            Container container = new Container(mod);
            ModList.get().basaltAdd(container);
            containers.add(container);
            infos.put(container, mod);
        }
        for (Container container : containers) {
            guarded(container, () -> construct(container, infos.get(container)));
        }
        ConfigTracker.INSTANCE.loadConfigs(ModConfig.Type.LOCAL, FMLPaths.CONFIGDIR.get());
        lifecycle(containers, FMLConstructModEvent::new);
        lifecycle(containers, FMLCommonSetupEvent::new);
        lifecycle(containers, FMLDedicatedServerSetupEvent::new);
        lifecycle(containers, InterModEnqueueEvent::new);
        lifecycle(containers, InterModProcessEvent::new);
        lifecycle(containers, FMLLoadCompleteEvent::new);
        return new NeoForgeHooks();
    }

    private interface Step {
        void run() throws Exception;
    }

    private static void guarded(ModContainer container, Step step) {
        ModLoadingContext.get().setActiveContainer(container);
        try {
            step.run();
        } catch (Throwable failure) {
            Throwable cause = failure instanceof java.lang.reflect.InvocationTargetException wrapped
                ? wrapped.getCause() : failure;
            ModLog.error("Mod " + container.getModId() + " failed to load", cause);
        } finally {
            ModLoadingContext.get().setActiveContainer(null);
        }
    }

    private static void lifecycle(List<Container> containers,
        BiFunction<ModContainer, DeferredWorkQueue, ParallelDispatchEvent> make) {
        DeferredWorkQueue queue = new DeferredWorkQueue("basalt");
        for (Container container : containers) {
            guarded(container, () -> container.acceptEvent(
                (ParallelDispatchEvent & IModBusEvent) make.apply(container, queue)));
        }
        try {
            queue.runTasks();
        } catch (Throwable failure) {
            ModLog.error("A mod's deferred setup work failed", failure);
        }
    }

    private static void construct(Container container, ModInfo mod) throws Exception {
        ClassLoader loader = ClassLoader.getSystemClassLoader();
        for (Annotations.Found found : Annotations.find(mod.jar, "net.neoforged.fml.common.Mod")) {
            if (!container.getModId().equals(found.values().get("value")) || clientOnly(found)) {
                continue;
            }
            Class<?> type = Class.forName(found.className(), true, loader);
            if (type.getConstructors().length == 0) {
                // A Kotlin object: initialising the class already constructed it.
                type.getField("INSTANCE").get(null);
                continue;
            }
            Constructor<?> constructor = type.getConstructors()[0];
            Object[] arguments = new Object[constructor.getParameterCount()];
            for (int at = 0; at < arguments.length; at++) {
                Class<?> wanted = constructor.getParameterTypes()[at];
                arguments[at] = wanted == IEventBus.class ? container.getEventBus()
                    : wanted == Dist.class ? Dist.DEDICATED_SERVER
                    : wanted.isInstance(container) || wanted == ModContainer.class ? container : null;
            }
            constructor.newInstance(arguments);
        }
        for (Annotations.Found found : Annotations.find(mod.jar, "net.neoforged.fml.common.EventBusSubscriber")) {
            Object modId = found.values().get("modid");
            boolean mine = modId == null || modId.equals("") || modId.equals(container.getModId());
            if (mine && !clientOnly(found)) {
                subscribe(container, Class.forName(found.className(), true, loader));
            }
        }
    }

    private static boolean clientOnly(Annotations.Found found) {
        Object dist = found.values().containsKey("dist") ? found.values().get("dist") : found.values().get("value");
        return dist instanceof List<?> list && !list.isEmpty() && !list.contains("DEDICATED_SERVER");
    }

    @SuppressWarnings("unchecked")
    private static void subscribe(Container container, Class<?> type) throws IllegalAccessException {
        for (Method method : type.getDeclaredMethods()) {
            SubscribeEvent annotation = method.getAnnotation(SubscribeEvent.class);
            if (annotation == null || !Modifier.isStatic(method.getModifiers()) || method.getParameterCount() != 1) {
                continue;
            }
            Class<? extends Event> event = (Class<? extends Event>) method.getParameterTypes()[0];
            method.setAccessible(true);
            MethodHandle handle = MethodHandles.lookup().unreflect(method);
            IEventBus bus = IModBusEvent.class.isAssignableFrom(event) ? container.getEventBus() : NeoForge.EVENT_BUS;
            bus.addListener(annotation.priority(), annotation.receiveCanceled(), (Class<Event>) event, happened -> {
                try {
                    handle.invoke(happened);
                } catch (RuntimeException | Error failure) {
                    throw failure;
                } catch (Throwable failure) {
                    throw new IllegalStateException(failure);
                }
            });
        }
    }
}
