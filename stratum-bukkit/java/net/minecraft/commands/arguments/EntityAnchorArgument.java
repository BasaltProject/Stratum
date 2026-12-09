// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.commands.arguments;
import net.minecraft.commands.suggestions.SuggestionContext;

import com.mojang.brigadier.LiteralMessage;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public class EntityAnchorArgument implements SerializableArgument.ContextFree<EntityAnchorArgument.Anchor> {
    public static final SerializableArgument.Type<EntityAnchorArgument> TYPE = SerializableArgument.singletonType(new EntityAnchorArgument());

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public SerializableArgument.Type type() {
        return TYPE;
    }

    private EntityAnchorArgument() {
    }

    private static final DynamicCommandExceptionType ERROR_INVALID = new DynamicCommandExceptionType(
        name -> new LiteralMessage("Invalid entity anchor position " + name));

    public static Anchor getAnchor(CommandContext<CommandSourceStack> context, String name) {
        return context.getArgument(name, Anchor.class);
    }

    public static ArgumentType<EntityAnchorArgument.Anchor> anchor() {
        return new EntityAnchorArgument().toBrigadier();
    }

    public Anchor parse(StringReader reader) throws CommandSyntaxException {
        int start = reader.getCursor();
        String name = reader.readUnquotedString();
        Anchor anchor = Anchor.getByName(name);
        if (anchor == null) {
            reader.setCursor(start);
            throw ERROR_INVALID.createWithContext(reader, name);
        }
        return anchor;
    }

    public CompletableFuture<Suggestions> listSuggestions(CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) {
        for (Anchor anchor : Anchor.values()) {
            if (anchor.name.startsWith(builder.getRemaining())) {
                builder.suggest(anchor.name);
            }
        }
        return builder.buildFuture();
    }

    public Collection<String> getExamples() {
        return List.of("eyes", "feet");
    }

    public static enum Anchor {
        FEET("feet"), EYES("eyes");

        private final String name;

        Anchor(String name) {
            this.name = name;
        }

        public static Anchor getByName(String name) {
            for (Anchor anchor : values()) {
                if (anchor.name.equals(name.toLowerCase(Locale.ROOT))) {
                    return anchor;
                }
            }
            return null;
        }

        public Vec3 apply(Entity entity) {
            return this == FEET ? entity.position() : entity.getEyePosition();
        }

        public Vec3 apply(CommandSourceStack source) {
            Entity entity = source.getEntity();
            return entity == null ? source.getPosition() : apply(entity);
        }
    }
}
