// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.commands.synchronization;

import com.google.gson.JsonObject;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.network.FriendlyByteBuf;

public interface ArgumentTypeInfo<A, T extends ArgumentTypeInfo.Template<A>> {
    void serializeToNetwork(T template, FriendlyByteBuf out);

    T deserializeFromNetwork(FriendlyByteBuf in);

    void serializeToJson(T template, JsonObject out);

    T unpack(A argument);

    interface Template<A> {
        A instantiate(CommandBuildContext context);

        ArgumentTypeInfo<A, ?> type();
    }
}
