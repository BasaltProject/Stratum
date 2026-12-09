package org.basaltmc.stratum.bukkit;

import org.bukkit.NamespacedKey;
import org.bukkit.generator.structure.StructureType;

final class BasaltStructureType extends StructureType {
    @Override
    public boolean is(io.papermc.paper.registry.TypedKey<org.bukkit.generator.structure.StructureType> other) {
        return getKey().asString().equals(other.key().asString());
    }

    @Override
    public boolean is(net.kyori.adventure.key.Key other) {
        return getKey().asString().equals(other.asString());
    }

    @Override
    public boolean is(io.papermc.paper.registry.tag.TagKey<org.bukkit.generator.structure.StructureType> tag) {
        return org.basaltmc.stratum.bukkit.RegistryElements.tagged(this, tag);
    }

    private final NamespacedKey key;

    BasaltStructureType(NamespacedKey key) {
        this.key = key;
    }

    @Override
    public NamespacedKey getKey() {
        return key;
    }

    @Override
    public String toString() {
        return "StructureType{" + key + "}";
    }
}
