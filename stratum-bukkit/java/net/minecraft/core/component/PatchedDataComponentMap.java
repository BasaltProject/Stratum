// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.core.component;

import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import it.unimi.dsi.fastutil.objects.Reference2ObjectMap;

public final class PatchedDataComponentMap implements DataComponentMap {
    private final DataComponentMap prototype;
    private it.unimi.dsi.fastutil.objects.Reference2ObjectMap<DataComponentType<?>, Optional<?>> patch =
        new it.unimi.dsi.fastutil.objects.Reference2ObjectLinkedOpenHashMap<>();
    private DataComponentPatch raw = DataComponentPatch.EMPTY;

    /** Mods may swap in a shared empty map to save memory, so every write takes its own copy first. */
    private void ensureMapOwnership() {
        if (!(patch instanceof it.unimi.dsi.fastutil.objects.Reference2ObjectLinkedOpenHashMap)) {
            patch = new it.unimi.dsi.fastutil.objects.Reference2ObjectLinkedOpenHashMap<>(patch);
        }
    }

    public PatchedDataComponentMap(DataComponentMap prototype) {
        this.prototype = prototype;
    }

    public static PatchedDataComponentMap fromPatch(DataComponentMap prototype, DataComponentPatch patch) {
        PatchedDataComponentMap map = new PatchedDataComponentMap(prototype);
        map.applyPatch(patch);
        return map;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T get(DataComponentType<? extends T> type) {
        Optional<?> changed = patch.get(type);
        return changed != null ? (T) changed.orElse(null) : prototype.get(type);
    }

    public boolean hasNonDefault(DataComponentType<?> type) {
        return patch.containsKey(type);
    }

    public <T> T set(DataComponentType<T> type, T value) {
        ensureMapOwnership();
        T previous = get(type);
        patch.put(type, Optional.of(value));
        return previous;
    }

    public <T> T set(TypedDataComponent<T> value) {
        return set(value.type(), value.value());
    }

    public <T> T remove(DataComponentType<? extends T> type) {
        ensureMapOwnership();
        T previous = get(type);
        patch.put(type, Optional.empty());
        return previous;
    }

    public void applyPatch(DataComponentPatch changes) {
        ensureMapOwnership();
        patch.putAll(changes.typedChanges());
        if (changes.data() != null) {
            raw = changes;
        }
    }

    public void restorePatch(DataComponentPatch changes) {
        ensureMapOwnership();
        patch.clear();
        applyPatch(changes);
    }

    public void clearPatch() {
        ensureMapOwnership();
        patch.clear();
        raw = DataComponentPatch.EMPTY;
    }

    public void setAll(DataComponentMap components) {
        ensureMapOwnership();
        for (TypedDataComponent<?> entry : components) {
            patch.put(entry.type(), Optional.of(entry.value()));
        }
    }

    @Override
    public Set<DataComponentType<?>> keySet() {
        Set<DataComponentType<?>> keys = new LinkedHashSet<>(prototype.keySet());
        for (Map.Entry<DataComponentType<?>, Optional<?>> entry : patch.entrySet()) {
            if (entry.getValue().isPresent()) {
                keys.add(entry.getKey());
            } else {
                keys.remove(entry.getKey());
            }
        }
        return keys;
    }

    @Override
    public Iterator<TypedDataComponent<?>> iterator() {
        return stream().iterator();
    }

    @Override
    public int size() {
        return keySet().size();
    }

    public DataComponentPatch asPatch() {
        return DataComponentPatch.merge(raw, patch);
    }

    public PatchedDataComponentMap copy() {
        PatchedDataComponentMap copy = new PatchedDataComponentMap(prototype);
        copy.ensureMapOwnership();
        copy.patch.putAll(patch);
        copy.raw = raw;
        return copy;
    }

    public DataComponentMap toImmutableMap() {
        DataComponentMap.Builder builder = DataComponentMap.builder();
        builder.addAll(prototype);
        for (Map.Entry<DataComponentType<?>, Optional<?>> entry : patch.entrySet()) {
            if (entry.getValue().isEmpty()) {
                builder.setUnchecked(entry.getKey(), null);
            } else {
                builder.setUnchecked(entry.getKey(), entry.getValue().get());
            }
        }
        return builder.build();
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof PatchedDataComponentMap other && prototype.equals(other.prototype)
            && patch.equals(other.patch) && raw.equals(other.raw);
    }

    @Override
    public int hashCode() {
        return prototype.hashCode() + 31 * patch.hashCode() + raw.hashCode();
    }

    @Override
    public String toString() {
        return "{" + keySet() + "}";
    }
    private PatchedDataComponentMap(DataComponentMap prototype, Reference2ObjectMap<DataComponentType<?>, Object> patch, boolean copyOnWrite) {
        
        throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.core.component.PatchedDataComponentMap#<init>");
    }
}
