// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.commands.arguments;
import net.minecraft.commands.suggestions.SuggestionContext;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Arrays;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.world.scores.DisplaySlot;

public class ScoreboardSlotArgument implements SerializableArgument.ContextFree<DisplaySlot> {
    public static final SerializableArgument.Type<ScoreboardSlotArgument> TYPE = SerializableArgument.singletonType(new ScoreboardSlotArgument());

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public SerializableArgument.Type type() {
        return TYPE;
    }

    private static final Collection<String> EXAMPLES = Arrays.asList("sidebar", "foo.bar");
    public static final DynamicCommandExceptionType ERROR_INVALID_VALUE = new DynamicCommandExceptionType(
        name -> Component.translatable("argument.scoreboardDisplaySlot.invalid", name));

    private ScoreboardSlotArgument() {}

    public static ArgumentType<DisplaySlot> displaySlot() {
        return new ScoreboardSlotArgument().toBrigadier();
    }

    public static DisplaySlot getDisplaySlot(CommandContext<CommandSourceStack> context, String name) {
        return context.getArgument(name, DisplaySlot.class);
    }

    public DisplaySlot parse(StringReader reader) throws CommandSyntaxException {
        String name = reader.readUnquotedString();
        for (DisplaySlot slot : DisplaySlot.values()) {
            if (slot.getSerializedName().equals(name)) {
                return slot;
            }
        }
        throw ERROR_INVALID_VALUE.createWithContext(reader, name);
    }

    public CompletableFuture<Suggestions> listSuggestions(CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) {
        for (DisplaySlot slot : DisplaySlot.values()) {
            if (slot.getSerializedName().startsWith(builder.getRemaining())) {
                builder.suggest(slot.getSerializedName());
            }
        }
        return builder.buildFuture();
    }

    public Collection<String> getExamples() {
        return EXAMPLES;
    }
}
