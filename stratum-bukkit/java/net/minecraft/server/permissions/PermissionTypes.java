// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.server.permissions;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.core.WritableRegistry;
public class PermissionTypes {
    public static MapCodec<? extends Permission> bootstrap(Registry<MapCodec<? extends Permission>> registry) {
        Registry.register(registry, Identifier.withDefaultNamespace("atom"), Permission.Atom.MAP_CODEC);
        return Registry.register(registry, Identifier.withDefaultNamespace("command_level"), Permission.HasCommandLevel.MAP_CODEC);
    }
    public static void bootstrap(WritableRegistry<MapCodec<? extends Permission>> registry) {
    }
}
