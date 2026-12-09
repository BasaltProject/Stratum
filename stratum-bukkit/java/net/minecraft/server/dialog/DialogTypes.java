// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.server.dialog;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
public class DialogTypes {
    public static MapCodec<? extends Dialog> bootstrap(Registry<MapCodec<? extends Dialog>> registry) {
        Registry.register(registry, "notice", NoticeDialog.MAP_CODEC);
        Registry.register(registry, "server_links", ServerLinksDialog.MAP_CODEC);
        Registry.register(registry, "dialog_list", DialogListDialog.MAP_CODEC);
        Registry.register(registry, "multi_action", MultiActionDialog.MAP_CODEC);
        return Registry.register(registry, "confirmation", ConfirmationDialog.MAP_CODEC);
    }
    public static void bootstrap(WritableRegistry<MapCodec<? extends Dialog>> registry) {
    }
}
