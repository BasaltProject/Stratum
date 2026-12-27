package org.basaltmc.stratum.mods.forge;

import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraftforge.eventbus.api.bus.CancellableEventBus;
import net.minecraftforge.eventbus.api.bus.EventBus;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.fml.ModContainer;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoadingStage;
import net.minecraftforge.fml.config.ConfigTracker;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.IModBusEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLConstructModEvent;
import net.minecraftforge.fml.event.lifecycle.FMLDedicatedServerSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.minecraftforge.fml.event.lifecycle.InterModEnqueueEvent;
import net.minecraftforge.fml.event.lifecycle.InterModProcessEvent;
import net.minecraftforge.fml.event.lifecycle.ModLifecycleEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.javafmlmod.FMLModContainer;
import net.minecraftforge.fml.loading.FMLPaths;
import org.basaltmc.stratum.mods.Annotations;
import org.basaltmc.stratum.mods.ClassPatches;
import org.basaltmc.stratum.mods.FmlDescriptor;
import org.basaltmc.stratum.mods.LoaderAdapter;
import org.basaltmc.stratum.mods.ModInfo;
import org.basaltmc.stratum.mods.ModJar;
import org.basaltmc.stratum.mods.ModLog;
import org.basaltmc.stratum.mods.PlatformJar;
import org.basaltmc.stratum.mods.ServerHooks;

public final class ForgeAdapter implements LoaderAdapter {
    private static final String kDescriptor = "META-INF/mods.toml";

    @Override
    public String id() {
        return "forge";
    }

    @Override
    public int priority() {
        return 2;
    }

    @Override
    public Map<String, String> platform() {
        return Map.of("forge", "68.0.2", "fml", "68.0.1", "javafml", "68", "lowcodefml", "68", "mixinextras", "0.5.5");
    }

    /** Forge publishes no list of the interfaces its build adds, so these are the ones named after their class. */
    private static final Map<String, String> kExtensions = Map.ofEntries(
        Map.entry("world/level/block/Block", "IForgeBlock"),
        Map.entry("world/level/block/state/BlockState", "IForgeBlockState"),
        Map.entry("world/item/Item", "IForgeItem"),
        Map.entry("world/item/ItemStack", "IForgeItemStack"),
        Map.entry("world/entity/Entity", "IForgeEntity"),
        Map.entry("world/entity/LivingEntity", "IForgeLivingEntity"),
        Map.entry("world/entity/player/Player", "IForgePlayer"),
        Map.entry("server/level/ServerPlayer", "IForgeServerPlayer"),
        Map.entry("world/level/material/Fluid", "IForgeFluid"),
        Map.entry("world/level/material/FluidState", "IForgeFluidState"),
        Map.entry("world/level/block/entity/BlockEntity", "IForgeBlockEntity"),
        Map.entry("world/level/Level", "IForgeLevel"),
        Map.entry("world/level/BlockGetter", "IForgeBlockGetter"),
        Map.entry("commands/CommandSourceStack", "IForgeCommandSourceStack"));

    @Override
    public Map<String, java.util.function.UnaryOperator<byte[]>> platformPatches() {
        Map<String, java.util.function.UnaryOperator<byte[]>> patches = new HashMap<>();
        kExtensions.forEach((type, extension) -> patches.put("net/minecraft/" + type,
            ClassPatches.implement(List.of("net/minecraftforge/common/extensions/" + extension))));
        return patches;
    }

    @Override
    public List<String> platformAccess() {
        String transformers = PlatformJar.text("forge-", "META-INF/accesstransformer.cfg");
        return transformers == null ? List.of() : List.of(transformers);
    }

    @Override
    public List<ModInfo> read(ModJar jar) throws IOException {
        return FmlDescriptor.read(this, jar, kDescriptor);
    }

    @Override
    public List<String> nestedJars(ModJar jar) throws IOException {
        return FmlDescriptor.nestedJars(jar);
    }

    /** Set up before mixins run: their plugins read the loader's state. */
    @Override
    public void prepare(List<ModInfo> mods, Path gameDirectory) {
        try {
            Fml.install(gameDirectory);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("The Forge loader could not be set up", failure);
        }
    }

    @Override
    public ServerHooks load(List<ModInfo> mods, Path gameDirectory) {
        List<FMLModContainer> containers = new ArrayList<>();
        Map<FMLModContainer, ModInfo> infos = new HashMap<>();
        for (ModInfo mod : mods) {
            FMLModContainer container = new FMLModContainer(Info.of(mod));
            ModList.basaltAdd(container);
            containers.add(container);
            infos.put(container, mod);
        }
        for (FMLModContainer container : containers) {
            guarded(container, () -> construct(container, infos.get(container)));
        }
        ConfigTracker.loadConfigs(ModConfig.Type.COMMON, FMLPaths.CONFIGDIR.get());
        lifecycle(containers, ModLoadingStage.CONSTRUCT, FMLConstructModEvent::new);
        lifecycle(containers, ModLoadingStage.COMMON_SETUP, FMLCommonSetupEvent::new);
        lifecycle(containers, ModLoadingStage.SIDED_SETUP, FMLDedicatedServerSetupEvent::new);
        lifecycle(containers, ModLoadingStage.ENQUEUE_IMC, InterModEnqueueEvent::new);
        lifecycle(containers, ModLoadingStage.PROCESS_IMC, InterModProcessEvent::new);
        lifecycle(containers, ModLoadingStage.COMPLETE, FMLLoadCompleteEvent::new);
        return new ForgeHooks();
    }

    private interface Step {
        void run() throws Exception;
    }

    private static void guarded(ModContainer container, Step step) {
        try {
            step.run();
        } catch (Throwable failure) {
            Throwable cause = failure instanceof java.lang.reflect.InvocationTargetException wrapped
                ? wrapped.getCause() : failure;
            ModLog.error("Mod " + container.getModId() + " failed to load", cause);
        }
    }

    private static void lifecycle(List<FMLModContainer> containers, ModLoadingStage stage,
        BiFunction<ModContainer, ModLoadingStage, ModLifecycleEvent> make) {
        for (FMLModContainer container : containers) {
            guarded(container, () -> post(make.apply(container, stage), container.getModBusGroup()));
        }
        try {
            stage.getDeferredWorkQueue().runTasks();
        } catch (Throwable failure) {
            ModLog.error("A mod's deferred setup work failed", failure);
        }
    }

    @SuppressWarnings("unchecked")
    private static void post(ModLifecycleEvent event, BusGroup group) throws ReflectiveOperationException {
        Method bus = event.getClass().getMethod("getBus", BusGroup.class);
        ((net.minecraftforge.eventbus.api.bus.EventBus<ModLifecycleEvent>) bus.invoke(null, group)).post(event);
    }

    private static void construct(FMLModContainer container, ModInfo mod) throws Exception {
        ClassLoader loader = ClassLoader.getSystemClassLoader();
        for (Annotations.Found found : Annotations.find(mod.jar, "net.minecraftforge.fml.common.Mod")) {
            if (!container.getModId().equals(found.values().get("value"))) {
                continue;
            }
            Class<?> type = Class.forName(found.className(), true, loader);
            Constructor<?> constructor = type.getConstructors()[0];
            Object[] arguments = new Object[constructor.getParameterCount()];
            for (int at = 0; at < arguments.length; at++) {
                Class<?> wanted = constructor.getParameterTypes()[at];
                arguments[at] = wanted == FMLJavaModLoadingContext.class ? container.basaltContext() : null;
            }
            container.basaltInstance(constructor.newInstance(arguments));
        }
        for (Annotations.Found found
            : Annotations.find(mod.jar, "net.minecraftforge.fml.common.Mod$EventBusSubscriber")) {
            Object modId = found.values().get("modid");
            boolean mine = modId == null || modId.equals("") || modId.equals(container.getModId());
            if (mine && !clientOnly(found)) {
                subscribe(container, Class.forName(found.className(), true, loader));
            }
        }
    }

    private static boolean clientOnly(Annotations.Found found) {
        return found.values().get("value") instanceof List<?> list && !list.isEmpty()
            && !list.contains("DEDICATED_SERVER");
    }

    /** Forge's bus refuses to scan a class with a single listener, so that one is added by hand. */
    private static void subscribe(FMLModContainer container, Class<?> type) throws ReflectiveOperationException {
        List<Method> listeners = new ArrayList<>();
        boolean modBus = false;
        for (Method method : type.getDeclaredMethods()) {
            if (method.isAnnotationPresent(SubscribeEvent.class)) {
                listeners.add(method);
                modBus |= IModBusEvent.class.isAssignableFrom(method.getParameterTypes()[0]);
            }
        }
        BusGroup group = modBus ? container.getModBusGroup() : BusGroup.DEFAULT;
        if (listeners.size() > 1) {
            group.register(MethodHandles.privateLookupIn(type, MethodHandles.lookup()), type);
        } else if (listeners.size() == 1) {
            listen(group, listeners.get(0));
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void listen(BusGroup group, Method method) throws ReflectiveOperationException {
        Class<?> event = method.getParameterTypes()[0];
        Object bus = IModBusEvent.class.isAssignableFrom(event)
            ? event.getMethod("getBus", BusGroup.class).invoke(null, group) : event.getField("BUS").get(null);
        method.setAccessible(true);
        byte priority = method.getAnnotation(SubscribeEvent.class).priority();
        Function<Object, Object> call = happened -> {
            try {
                return method.invoke(null, happened);
            } catch (java.lang.reflect.InvocationTargetException failure) {
                throw new IllegalStateException(failure.getCause());
            } catch (IllegalAccessException failure) {
                throw new IllegalStateException(failure);
            }
        };
        if (method.getReturnType() == boolean.class) {
            ((CancellableEventBus) bus).addListener(priority,
                (Predicate) happened -> (Boolean) call.apply(happened));
        } else {
            ((EventBus<net.minecraftforge.eventbus.internal.Event>) bus)
                .addListener(priority, happened -> call.apply(happened));
        }
    }
}
