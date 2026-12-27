// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.commands.suggestions;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.CommandSourceStack;
public class SuggestionProviders {
    public static SuggestionProvider<CommandSourceStack> serverOnly(ServerOnlyCustomSuggestion provider) {
        return (context, builder) -> provider.generate(net.minecraft.server.MinecraftServer.getServer(),
            (com.mojang.brigadier.context.CommandContext) context, builder);
    }
}
