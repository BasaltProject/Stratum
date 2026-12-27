// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.core.registries;

import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;

public class BuiltinRegistryBuilder {
    public final WritableRegistry<Registry<?>> registry;

    @SuppressWarnings("unchecked")
    BuiltinRegistryBuilder(Registry<? extends Registry<?>> root) {
        this.registry = (WritableRegistry<Registry<?>>) root;
    }
}
