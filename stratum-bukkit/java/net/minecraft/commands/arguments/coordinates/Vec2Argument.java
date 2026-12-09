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
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec2;

public class Vec2Argument implements SerializableArgument.ContextFree<Coordinates> {
    public static final SerializableArgument.Type<Vec2Argument> TYPE = new SerializableArgument.Type<>(null, null);

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public SerializableArgument.Type type() {
        return TYPE;
    }

    private static final Collection<String> EXAMPLES = Arrays.asList("0 0", "~ ~", "0.1 -0.5", "~1 ~-2");
    public static final SimpleCommandExceptionType ERROR_NOT_COMPLETE = new SimpleCommandExceptionType(Component.translatable("argument.pos2d.incomplete"));
    private final boolean centerCorrect;

    public Vec2Argument(boolean centerCorrect) {
        this.centerCorrect = centerCorrect;
    }

    public static ArgumentType<Coordinates> vec2() {
        return new Vec2Argument(true).toBrigadier();
    }

    public static ArgumentType<Coordinates> vec2(boolean centerCorrect) {
        return new Vec2Argument(centerCorrect).toBrigadier();
    }

    public static Vec2 getVec2(CommandContext<CommandSourceStack> context, String name) {
        net.minecraft.world.phys.Vec3 pos = context.getArgument(name, Coordinates.class).getPosition(context.getSource());
        return new Vec2((float) pos.x, (float) pos.z);
    }

    public Coordinates parse(StringReader reader) throws CommandSyntaxException {
        int start = reader.getCursor();
        if (!reader.canRead()) {
            throw ERROR_NOT_COMPLETE.createWithContext(reader);
        }
        WorldCoordinate x = WorldCoordinate.parseDouble(reader, centerCorrect);
        if (!reader.canRead() || reader.peek() != ' ') {
            reader.setCursor(start);
            throw ERROR_NOT_COMPLETE.createWithContext(reader);
        }
        reader.skip();
        return new WorldCoordinates(x, new WorldCoordinate(true, 0.0), WorldCoordinate.parseDouble(reader, centerCorrect));
    }

    public CompletableFuture<Suggestions> listSuggestions(CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) {
        return builder.buildFuture();
    }

    public Collection<String> getExamples() {
        return EXAMPLES;
    }
}
