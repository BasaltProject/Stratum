package org.basaltmc.stratum.bukkit.facade;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageType;

/** Builds damage type keys and the reference holders that damage sources carry. */
public final class DamageKeys {
    private DamageKeys() {}

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static ResourceKey<DamageType> of(String path) {
        return (ResourceKey<DamageType>) (ResourceKey) ResourceKey.create(Registries.DAMAGE_TYPE, Identifier.withDefaultNamespace(path));
    }

    @SuppressWarnings("unchecked")
    public static Holder<DamageType> holder(ResourceKey<DamageType> key) {
        net.minecraft.server.MinecraftServer server = net.minecraft.server.MinecraftServer.getServer();
        if (server != null) {
            var found = server.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).get(key.identifier());
            if (found.isPresent()) {
                return (Holder<DamageType>) (Holder<?>) found.get();
            }
        }
        return Holder.Reference.createStandAlone(null, key);
    }
}
