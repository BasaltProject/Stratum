// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.network.protocol.common;

import net.minecraft.network.protocol.cookie.ServerCookiePacketListener;
import net.minecraft.network.PacketProcessor;
public interface ServerCommonPacketListener extends ServerCookiePacketListener, PacketProcessor.Handler {
    void handleKeepAlive(ServerboundKeepAlivePacket packet);
    void handlePong(ServerboundPongPacket serverboundPongPacket);
    void handleCustomPayload(ServerboundCustomPayloadPacket packet);
    void handleResourcePackResponse(ServerboundResourcePackPacket packet);
    void handleClientInformation(ServerboundClientInformationPacket packet);
    void handleCustomClickAction(ServerboundCustomClickActionPacket packet);
}
