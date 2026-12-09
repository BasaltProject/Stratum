// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.commands.arguments;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.network.chat.Component;
import java.util.Arrays;
import java.util.List;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import net.minecraft.commands.SharedSuggestionProvider;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.world.item.SwingAnimationType;
public class SwingAnimationArgument implements SerializableArgument.ContextFree<SwingAnimationType> {
    public static final SerializableArgument.Type<SwingAnimationArgument> TYPE = SerializableArgument.singletonType(new SwingAnimationArgument());

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public SerializableArgument.Type type() {
        return TYPE;
    }

    private SwingAnimationArgument() {
    }

    private static final Collection<String> kExamples = List.of(SwingAnimationType.WHACK.getSerializedName(), SwingAnimationType.STAB.getSerializedName());
    private static final DynamicCommandExceptionType kInvalid = new DynamicCommandExceptionType(value -> Component.translatableEscape("argument.swing_animation.invalid", value));

    public SwingAnimationType parse(StringReader reader) throws CommandSyntaxException {
        String text = reader.readUnquotedString();
        SwingAnimationType found = SwingAnimationType.byName(text, null);
        if (found == null) {
            throw kInvalid.createWithContext(reader, text);
        }
        return found;
    }
    public CompletableFuture<Suggestions> listSuggestions(CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) {
        return context.getSource() instanceof SharedSuggestionProvider
            ? SharedSuggestionProvider.suggest(Arrays.stream(SwingAnimationType.values()).map(SwingAnimationType::getSerializedName), builder) : Suggestions.empty();
    }
    public Collection<String> getExamples() {
        return kExamples;
    }
    public static ArgumentType<SwingAnimationType> swingAnimationType() {
        return new SwingAnimationArgument().toBrigadier();
    }
    public static SwingAnimationType getSwingAnimationType(CommandContext<CommandSourceStack> context, String name) throws CommandSyntaxException {
        return context.getArgument(name, SwingAnimationType.class);
    }
}
