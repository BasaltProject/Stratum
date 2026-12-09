package org.basaltmc.stratum.bukkit;

import org.bukkit.GameEvent;
import org.bukkit.NamespacedKey;

final class BasaltGameEvent extends GameEvent {
    @Override
    public boolean is(io.papermc.paper.registry.TypedKey<org.bukkit.GameEvent> other) {
        return getKey().asString().equals(other.key().asString());
    }

    @Override
    public boolean is(net.kyori.adventure.key.Key other) {
        return getKey().asString().equals(other.asString());
    }

    @Override
    public boolean is(io.papermc.paper.registry.tag.TagKey<org.bukkit.GameEvent> tag) {
        return org.basaltmc.stratum.bukkit.RegistryElements.tagged(this, tag);
    }

    private final NamespacedKey key;

    BasaltGameEvent(NamespacedKey key) {
        this.key = key;
    }

    @Override
    public NamespacedKey getKey() {
        return key;
    }

    @Override
    public int getRange() {
        return switch (key.getKey()) {
            case "jukebox_play", "jukebox_stop_play" -> 10;
            case "shriek" -> 32;
            default -> 16;
        };
    }

    @Override
    public int getVibrationLevel() {
        return WorldEnvNatives.gameEventFrequency(key.getKey());
    }

    @Override
    public String toString() {
        return "GameEvent{" + key + "}";
    }
}
