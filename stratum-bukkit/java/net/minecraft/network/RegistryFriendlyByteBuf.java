// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.RegistryAccess;
import java.util.function.Function;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.IdMapProvider;

public class RegistryFriendlyByteBuf extends FriendlyByteBuf {
    private final RegistryAccess access;

    public RegistryFriendlyByteBuf(ByteBuf source, RegistryAccess access) {
        super(source);
        this.access = access;
    }

    public RegistryAccess registryAccess() {
        return access;
    }
    public static Function<ByteBuf, RegistryFriendlyByteBuf> decorator(RegistryAccess registryAccess) {
        return buf -> new RegistryFriendlyByteBuf(buf, registryAccess);
    }
    public RegistryFriendlyByteBuf(ByteBuf source, HolderGetter.Provider registries, IdMapProvider ids) {
        super((io.netty.buffer.ByteBuf) null);
        throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.network.RegistryFriendlyByteBuf#<init>");
    }
    public HolderGetter.Provider registries() {
        throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.network.RegistryFriendlyByteBuf#registries");
    }
    public IdMapProvider ids() {
        throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.network.RegistryFriendlyByteBuf#ids");
    }
}
