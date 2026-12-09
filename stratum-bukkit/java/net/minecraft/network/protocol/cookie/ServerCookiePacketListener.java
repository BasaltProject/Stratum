// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.network.protocol.cookie;

import net.minecraft.network.protocol.game.ServerPacketListener;
import net.minecraft.network.ServerboundPacketListener;
public interface ServerCookiePacketListener extends ServerPacketListener, ServerboundPacketListener {
    void handleCookieResponse(ServerboundCookieResponsePacket packet);
}
