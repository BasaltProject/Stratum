package org.basaltmc.stratum.mods.forge;

import java.lang.reflect.Field;
import java.nio.file.Path;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLConfig;
import net.minecraftforge.fml.loading.FMLLoader;
import net.minecraftforge.fml.loading.FMLPaths;

/** Gives the loader's static accessors the answers its own boot would have, without running that boot. */
final class Fml {
    private Fml() {}

    static void install(Path gameDirectory) throws ReflectiveOperationException {
        set("dist", Dist.DEDICATED_SERVER);
        set("gamePath", gameDirectory);
        set("naming", "mojang");
        set("production", true);
        FMLPaths.loadAbsolutePaths(gameDirectory);
        FMLConfig.load();
        emptyLoadingModList();
    }

    private static void emptyLoadingModList() throws ReflectiveOperationException {
        Class<?> state = Class.forName("net.minecraftforge.fml.loading.ModSorter$State");
        java.lang.reflect.Constructor<?> create = state.getDeclaredConstructors()[0];
        create.setAccessible(true);
        Object[] empty = new Object[create.getParameterCount()];
        java.util.Arrays.fill(empty, java.util.List.of());
        Field temp = Class.forName("net.minecraftforge.fml.loading.LoadingModListImpl").getDeclaredField("temp");
        temp.setAccessible(true);
        temp.set(null, create.newInstance(empty));
    }

    private static void set(String name, Object value) throws ReflectiveOperationException {
        Field field = FMLLoader.class.getDeclaredField(name);
        field.setAccessible(true);
        field.set(null, value);
    }
}
