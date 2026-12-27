package net.minecraftforge.fml;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraftforge.forgespi.language.IModFileInfo;
import net.minecraftforge.forgespi.language.IModInfo;
import net.minecraftforge.forgespi.language.ModFileScanData;

/** Basalt's mod list; it precedes the loader's own class, which needs its whole discovery machinery. */
public final class ModList {
    private static final Map<String, ModContainer> kContainers = new LinkedHashMap<>();

    private ModList() {}

    public static void basaltAdd(ModContainer container) {
        kContainers.put(container.getModId(), container);
    }

    public static boolean isLoaded(String id) {
        return id.equals("forge") || id.equals("minecraft") || kContainers.containsKey(id);
    }

    public static int size() {
        return kContainers.size();
    }

    public static Optional<? extends ModContainer> getModContainerById(String id) {
        return Optional.ofNullable(kContainers.get(id));
    }

    @SuppressWarnings("unchecked")
    public static <T> Optional<T> getModObjectById(String id) {
        return getModContainerById(id).map(container -> (T) container.getMod());
    }

    public static Optional<? extends ModContainer> getModContainerByObject(Object mod) {
        return kContainers.values().stream().filter(container -> container.matches(mod)).findFirst();
    }

    public static List<IModInfo> getMods() {
        return kContainers.values().stream().map(ModContainer::getModInfo).toList();
    }

    public static List<ModContainer> getLoadedMods() {
        return new ArrayList<>(kContainers.values());
    }

    public static List<IModFileInfo> getModFiles() {
        return List.of();
    }

    public static IModFileInfo getModFileById(String id) {
        return getModContainerById(id).map(container -> container.getModInfo().getOwningFile()).orElse(null);
    }

    public static List<ModFileScanData> getAllScanData() {
        return List.of();
    }

    public static void forEachModContainer(BiConsumer<String, ModContainer> action) {
        kContainers.forEach(action);
    }

    public static void forEachModInOrder(Consumer<ModContainer> action) {
        kContainers.values().forEach(action);
    }

    public static <T> Stream<T> applyForEachModContainer(Function<ModContainer, T> function) {
        return kContainers.values().stream().map(function);
    }
}
