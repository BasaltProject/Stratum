// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.core;

import java.util.Optional;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import com.mojang.serialization.DynamicOps;
import net.minecraft.resources.RegistryOps;

public interface HolderGetter<T> extends HolderOwner<T> {
    Optional<Holder.Reference<T>> get(ResourceKey<T> key);

    default Holder.Reference<T> getOrThrow(ResourceKey<T> key) {
        return get(key).orElseThrow(() -> new IllegalStateException("Missing element " + key));
    }

    Optional<HolderSet.Named<T>> get(TagKey<T> key);

    default HolderSet.Named<T> getOrThrow(TagKey<T> key) {
        return get(key).orElseThrow(() -> new IllegalStateException("Missing tag " + key));
    }

    interface Provider {
        <T> Optional<? extends HolderGetter<T>> lookup(ResourceKey<? extends Registry<? extends T>> registryKey);

        default <T> HolderGetter<T> lookupOrThrow(ResourceKey<? extends Registry<? extends T>> registryKey) {
            return this.<T>lookup(registryKey).orElseThrow(() -> new IllegalStateException("Missing registry " + registryKey));
        }
            default <T> Optional<Holder.Reference<T>> get(ResourceKey<T> id) {
        return this.<T>lookup(id.registryKey()).flatMap(lookup -> lookup.get(id));
        }
        default <T> Holder.Reference<T> getOrThrow(ResourceKey<T> id) {
        return this.<T>get(id).orElseThrow(() -> new IllegalStateException("Missing element " + id));
        }
        default <T> Optional<HolderSet.Named<T>> get(TagKey<T> id) {
        return this.<T>lookup(id.registry()).flatMap(lookup -> lookup.get(id));
        }
        default <T> HolderSet.Named<T> getOrThrow(TagKey<T> id) {
        return this.<T>get(id).orElseThrow(() -> new IllegalStateException("Missing tag " + id));
        }
        default <V> RegistryOps<V> createSerializationContext(DynamicOps<V> parent) {
            throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.core.HolderGetter.Provider#createSerializationContext");
        }
        default HolderGetter.Provider withFallback(HolderGetter.Provider fallback) {
            throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.core.HolderGetter.Provider#withFallback");
        }
}
    default Optional<Holder<T>> getRandomElementOf(TagKey<T> tag, RandomSource random) {
        return get(tag).flatMap(set -> set.getRandomElement(random));
    }
    default Iterable<Holder<T>> getTagOrEmpty(TagKey<T> id) {
        throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.core.HolderGetter#getTagOrEmpty");
    }
}
