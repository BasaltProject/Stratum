package org.basaltmc.stratum.mods.neoforge;

import java.lang.reflect.Field;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.fml.loading.LoadingModList;
import net.neoforged.fml.loading.moddiscovery.ModFileInfo;
import org.basaltmc.stratum.mods.ModInfo;

/** Gives the loader's static accessors the answers its own boot would have, without running that boot. */
final class Fml {
    private Fml() {}

    @SuppressWarnings({"unchecked", "removal"})
    static void install(Path gameDirectory, List<ModInfo> mods) throws ReflectiveOperationException {
        Field handle = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
        handle.setAccessible(true);
        sun.misc.Unsafe unsafe = (sun.misc.Unsafe) handle.get(null);
        FMLLoader loader = (FMLLoader) unsafe.allocateInstance(FMLLoader.class);
        set(unsafe, loader, "dist", Dist.DEDICATED_SERVER);
        set(unsafe, loader, "gameDir", gameDirectory);
        Field production = FMLLoader.class.getDeclaredField("production");
        unsafe.putBoolean(loader, unsafe.objectFieldOffset(production), true);
        Field current = FMLLoader.class.getDeclaredField("current");
        current.setAccessible(true);
        ((AtomicReference<FMLLoader>) current.get(null)).set(loader);
        set(unsafe, loader, "loadingModList", loadingModList(unsafe, mods));
        FMLPaths.loadAbsolutePaths(gameDirectory);
    }

    /** Only what mods look up before startup: a file per mod id, with its version. */
    @SuppressWarnings({"deprecation", "removal"})
    private static LoadingModList loadingModList(sun.misc.Unsafe unsafe, List<ModInfo> mods)
        throws ReflectiveOperationException {
        LoadingModList list = LoadingModList.of(List.of(), List.of(), List.of(), List.of(), List.of(), Map.of());
        Map<String, ModFileInfo> files = new HashMap<>();
        Field entries = ModFileInfo.class.getDeclaredField("mods");
        for (ModInfo mod : mods) {
            ModFileInfo file = (ModFileInfo) unsafe.allocateInstance(ModFileInfo.class);
            unsafe.putObject(file, unsafe.objectFieldOffset(entries), List.of(new Container(mod).getModInfo()));
            files.put(mod.id, file);
        }
        Field byId = LoadingModList.class.getDeclaredField("fileById");
        unsafe.putObject(list, unsafe.objectFieldOffset(byId), files);
        return list;
    }

    @SuppressWarnings({"deprecation", "removal"})
    private static void set(sun.misc.Unsafe unsafe, Object target, String name, Object value)
        throws ReflectiveOperationException {
        unsafe.putObject(target, unsafe.objectFieldOffset(FMLLoader.class.getDeclaredField(name)), value);
    }
}
