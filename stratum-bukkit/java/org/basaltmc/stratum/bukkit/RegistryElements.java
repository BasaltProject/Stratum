package org.basaltmc.stratum.bukkit;

import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.tag.TagKey;
import net.kyori.adventure.key.Key;
import org.bukkit.Keyed;
import org.bukkit.Registry;

public final class RegistryElements {
    private RegistryElements() {}

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static boolean tagged(Keyed entry, TagKey<?> tag) {
        Registry registry = RegistryAccess.registryAccess()
            .getRegistry((io.papermc.paper.registry.RegistryKey) tag.registryKey());
        return registry.hasTag(tag) && registry.getTag(tag).contains(
            TypedKey.create((io.papermc.paper.registry.RegistryKey) tag.registryKey(), (Key) entry.getKey()));
    }
}
