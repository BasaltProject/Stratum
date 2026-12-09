package org.basaltmc.stratum.bukkit.dialog;

import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryBuilder;
import io.papermc.paper.registry.RegistryBuilderFactory;
import io.papermc.paper.registry.RegistryElement;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.data.RegistryBuilderProvider;
import io.papermc.paper.registry.holder.RegistryHolder;
import io.papermc.paper.registry.set.RegistryHolderSet;
import io.papermc.paper.registry.set.RegistryHolderSetBuilder;
import io.papermc.paper.registry.set.RegistrySetProvider;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;
import org.bukkit.Keyed;

public final class BasaltRegistrySets implements RegistrySetProvider {
    @Override
    @SuppressWarnings("unchecked")
    public <T extends Keyed & RegistryElement.Inlineable<T, E, B>, E, B extends RegistryBuilder<T>>
            RegistryHolderSetBuilder<T, E, B> registryHolderSetBuilder(RegistryKey<T> registry) {
        List<RegistryHolder<T, E>> holders = new ArrayList<>();
        return new RegistryHolderSetBuilder<T, E, B>() {
            @Override
            public RegistryHolderSetBuilder<T, E, B> add(T value) {
                holders.add(inlined(registry, value));
                return this;
            }

            @Override
            public RegistryHolderSetBuilder<T, E, B> add(TypedKey<T> key) {
                holders.add(reference(key));
                return this;
            }

            @Override
            public RegistryHolderSetBuilder<T, E, B> add(Consumer<RegistryBuilderFactory<T, ? extends B>> value) {
                return add(RegistryBuilderProvider.instance().create(registry, value));
            }

            @Override
            public RegistryHolderSet<T, E> build() {
                return set(registry, List.copyOf(holders));
            }
        };
    }

    @SuppressWarnings("unchecked")
    private static <T extends RegistryElement.Buildable<T, E, ?>, E> RegistryHolder<T, E> inlined(RegistryKey<T> registry,
            T value) {
        return new RegistryHolder.Inlined<T, E>() {
            @Override
            public RegistryKey<T> registryKey() {
                return registry;
            }

            @Override
            public T value() {
                return value;
            }

            @Override
            public E entry() {
                return (E) BasaltInlineRegistries.entry(value);
            }
        };
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static <T extends RegistryElement.Buildable<T, E, ?>, E> RegistryHolder<T, E> reference(TypedKey<T> key) {
        return new RegistryHolder.Reference<T, E>() {
            @Override
            public TypedKey<T> key() {
                return key;
            }

            @Override
            public RegistryKey<T> registryKey() {
                return (RegistryKey<T>) key.registryKey();
            }

            @Override
            public T value() {
                org.bukkit.Registry found = RegistryAccess.registryAccess().getRegistry((RegistryKey) key.registryKey());
                return (T) found.getOrThrow(key.key());
            }

            @Override
            public E entry() {
                return (E) BasaltInlineRegistries.entry(value());
            }
        };
    }

    private static <T extends RegistryElement.Buildable<T, E, ?>, E> RegistryHolderSet<T, E> set(RegistryKey<T> registry,
            List<RegistryHolder<T, E>> holders) {
        return new RegistryHolderSet<T, E>() {
            @Override
            public RegistryKey<T> registryKey() {
                return registry;
            }

            @Override
            public int size() {
                return holders.size();
            }

            @Override
            public Collection<RegistryHolder<T, E>> holders() {
                return holders;
            }
        };
    }
}
