package net.neoforged.fml;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;
import net.neoforged.neoforgespi.language.IModFileInfo;
import net.neoforged.neoforgespi.language.IModInfo;
import net.neoforged.neoforgespi.language.ModFileScanData;

/** Basalt's mod list; it precedes the loader's own class, which needs its whole discovery machinery. */
public class ModList {
    private static final ModList kInstance = new ModList();
    private final Map<String, ModContainer> containers = new LinkedHashMap<>();

    private ModList() {}

    public static ModList get() {
        return kInstance;
    }

    public void basaltAdd(ModContainer container) {
        containers.put(container.getModId(), container);
    }

    public boolean isLoaded(String id) {
        return id.equals("neoforge") || id.equals("minecraft") || containers.containsKey(id);
    }

    public int size() {
        return containers.size();
    }

    public Optional<? extends ModContainer> getModContainerById(String id) {
        return Optional.ofNullable(containers.get(id));
    }

    public List<IModInfo> getMods() {
        return containers.values().stream().map(ModContainer::getModInfo).toList();
    }

    public List<ModContainer> getSortedMods() {
        return new ArrayList<>(containers.values());
    }

    public List<IModFileInfo> getModFiles() {
        return List.of();
    }

    public IModFileInfo getModFileById(String id) {
        return getModContainerById(id).map(container -> container.getModInfo().getOwningFile()).orElse(null);
    }

    public List<ModFileScanData> getAllScanData() {
        return List.of();
    }

    public void forEachModContainer(BiConsumer<String, ModContainer> action) {
        containers.forEach(action);
    }

    public void forEachModInOrder(Consumer<ModContainer> action) {
        containers.values().forEach(action);
    }

    public <T> Stream<T> applyForEachModContainer(Function<ModContainer, T> function) {
        return containers.values().stream().map(function);
    }
}
