// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.network.protocol.handshake;
import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.protocol.game.ServerPacketListener;
import net.minecraft.network.ServerboundPacketListener;
public interface ServerHandshakePacketListener extends ServerPacketListener, ServerboundPacketListener {
    default ConnectionProtocol protocol() {
        return ConnectionProtocol.HANDSHAKING;
    }
    void handleIntention(ClientIntentionPacket packet);
}
