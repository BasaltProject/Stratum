// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.commands.suggestions;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.concurrent.CompletableFuture;
import net.minecraft.server.MinecraftServer;
public interface ServerOnlyCustomSuggestion extends CustomSuggestion {
    default CompletableFuture<Suggestions> generate(CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) throws CommandSyntaxException {
        return generate(MinecraftServer.getServer(), context, builder);
    }
    CompletableFuture<Suggestions> generate(MinecraftServer server, CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) throws CommandSyntaxException;
    default SerializableCustomSuggestion serializable() {
        throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.commands.suggestions.ServerOnlyCustomSuggestion#serializable");
    }
}
