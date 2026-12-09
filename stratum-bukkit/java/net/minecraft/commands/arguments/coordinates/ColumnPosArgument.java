// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.commands.arguments.coordinates;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.suggestions.SuggestionContext;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Arrays;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ColumnPos;

public class ColumnPosArgument implements SerializableArgument.ContextFree<Coordinates> {
    public static final SerializableArgument.Type<ColumnPosArgument> TYPE = SerializableArgument.singletonType(new ColumnPosArgument());

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public SerializableArgument.Type type() {
        return TYPE;
    }

    private ColumnPosArgument() {
    }

    private static final Collection<String> EXAMPLES = Arrays.asList("0 0", "~ ~", "~1 ~-2", "^ ^", "^-1 ^0");
    public static final SimpleCommandExceptionType ERROR_NOT_COMPLETE = new SimpleCommandExceptionType(Component.translatable("argument.pos2d.incomplete"));

    public static ArgumentType<Coordinates> columnPos() {
        return new ColumnPosArgument().toBrigadier();
    }

    public static ColumnPos getColumnPos(CommandContext<CommandSourceStack> context, String name) {
        BlockPos pos = context.getArgument(name, Coordinates.class).getBlockPos(context.getSource());
        return new ColumnPos(pos.getX(), pos.getZ());
    }

    public Coordinates parse(StringReader reader) throws CommandSyntaxException {
        int start = reader.getCursor();
        if (!reader.canRead()) {
            throw ERROR_NOT_COMPLETE.createWithContext(reader);
        }
        WorldCoordinate x = WorldCoordinate.parseInt(reader);
        if (!reader.canRead() || reader.peek() != ' ') {
            reader.setCursor(start);
            throw ERROR_NOT_COMPLETE.createWithContext(reader);
        }
        reader.skip();
        return new WorldCoordinates(x, new WorldCoordinate(true, 0.0), WorldCoordinate.parseInt(reader));
    }

    public CompletableFuture<Suggestions> listSuggestions(CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) {
        return builder.buildFuture();
    }

    public Collection<String> getExamples() {
        return EXAMPLES;
    }
}
