package org.basaltmc.stratum.bukkit;

import org.bukkit.NamespacedKey;
import org.bukkit.generator.structure.Structure;
import org.bukkit.generator.structure.StructureType;

final class BasaltStructure extends Structure {
    @Override
    public boolean is(io.papermc.paper.registry.TypedKey<org.bukkit.generator.structure.Structure> other) {
        return getKey().asString().equals(other.key().asString());
    }

    @Override
    public boolean is(net.kyori.adventure.key.Key other) {
        return getKey().asString().equals(other.asString());
    }

    @Override
    public boolean is(io.papermc.paper.registry.tag.TagKey<org.bukkit.generator.structure.Structure> tag) {
        return org.basaltmc.stratum.bukkit.RegistryElements.tagged(this, tag);
    }

    private final NamespacedKey key;

    BasaltStructure(NamespacedKey key) {
        this.key = key;
    }

    @Override
    public NamespacedKey getKey() {
        return key;
    }

    @Override
    public StructureType getStructureType() {
        return StructureKinds.typeOf(key);
    }

    @Override
    public String toString() {
        return "Structure{" + key + "}";
    }
}
