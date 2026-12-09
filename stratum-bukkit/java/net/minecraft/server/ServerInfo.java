// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.server;

import net.minecraft.network.Connection;
import net.minecraft.network.ServerConnectionDetails;
public interface ServerInfo {
    default String getMotd() {
        return org.bukkit.Bukkit.getMotd();
    }
    default String getServerVersion() {
        return org.bukkit.Bukkit.getMinecraftVersion();
    }
    default int getPlayerCount() {
        return org.bukkit.Bukkit.getOnlinePlayers().size();
    }
    default int getMaxPlayers() {
        return org.bukkit.Bukkit.getMaxPlayers();
    }
    default boolean acceptsConnection(Connection connection, ServerConnectionDetails details) {
        return false;
    }
}
