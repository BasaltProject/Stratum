// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.commands.suggestions;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.concurrent.CompletableFuture;
public interface CustomSuggestion {
    CompletableFuture<Suggestions> generate(CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) throws CommandSyntaxException;
    SerializableCustomSuggestion serializable();
    default <T> SuggestionProvider<T> toBrigadier() {
        return new BrigadierWrapper<>(this);
    }
    static <T> CustomSuggestion.BrigadierWrapper<T> castOrThrow(SuggestionProvider<T> original) {
        throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.commands.suggestions.CustomSuggestion#castOrThrow");
    }
    static CustomSuggestion unwrapOrThrow(SuggestionProvider<?> original) {
        throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.commands.suggestions.CustomSuggestion#unwrapOrThrow");
    }
    record BrigadierWrapper<T>(CustomSuggestion suggestion) implements SuggestionProvider<T> {
        public CompletableFuture<Suggestions> getSuggestions(CommandContext<T> context, SuggestionsBuilder builder) throws CommandSyntaxException {
            return suggestion.generate((CommandContext<? extends SuggestionContext>) (CommandContext<?>) context, builder);
        }
        public <S extends SuggestionContext> CustomSuggestion.BrigadierWrapper<S> cast() {
            throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.commands.suggestions.CustomSuggestion.BrigadierWrapper#cast");
        }
    }
}
