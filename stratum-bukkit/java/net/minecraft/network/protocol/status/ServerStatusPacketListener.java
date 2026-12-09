// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.network.protocol.status;
import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.protocol.game.ServerPacketListener;
import net.minecraft.network.protocol.ping.ServerPingPacketListener;
import net.minecraft.network.ServerboundPacketListener;
public interface ServerStatusPacketListener extends ServerPacketListener, ServerPingPacketListener, ServerboundPacketListener {
    default ConnectionProtocol protocol() {
        return ConnectionProtocol.STATUS;
    }
    void handleStatusRequest(ServerboundStatusRequestPacket packet);
}
