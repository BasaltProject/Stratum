// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.server.dialog.body;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.core.WritableRegistry;
public class DialogBodyTypes {
    public static MapCodec<? extends DialogBody> bootstrap(Registry<MapCodec<? extends DialogBody>> registry) {
        Registry.register(registry, Identifier.withDefaultNamespace("item"), ItemBody.MAP_CODEC);
        return Registry.register(registry, Identifier.withDefaultNamespace("plain_message"), PlainMessage.MAP_CODEC);
    }
    public static void bootstrap(WritableRegistry<MapCodec<? extends DialogBody>> registry) {
    }
}
