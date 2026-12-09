// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.network.protocol.login;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import com.mojang.authlib.GameProfile;
import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
public record ClientboundLoginFinishedPacket(GameProfile gameProfile, UUID sessionId, byte options) implements Packet<ClientLoginPacketListener>, ConnectionOptionsPacket {
    public static final StreamCodec<ByteBuf, ClientboundLoginFinishedPacket> STREAM_CODEC = org.basaltmc.stratum.bukkit.net.GuardedCodecs.guard("ClientboundLoginFinishedPacket.STREAM_CODEC", () -> StreamCodec.composite(ByteBufCodecs.GAME_PROFILE, ClientboundLoginFinishedPacket::gameProfile, UUIDUtil.STREAM_CODEC, ClientboundLoginFinishedPacket::sessionId, ConnectionOptionsPacket.FLAG_FIELD_STREAM_CODEC, ClientboundLoginFinishedPacket::options, ClientboundLoginFinishedPacket::new));
    public PacketType<ClientboundLoginFinishedPacket> type() {
        return LoginPacketTypes.CLIENTBOUND_LOGIN_FINISHED;
    }
    public void handle(ClientLoginPacketListener listener) {
        listener.handleLoginFinished(this);
    }
    public boolean isTerminal() {
        return true;
    }
}
