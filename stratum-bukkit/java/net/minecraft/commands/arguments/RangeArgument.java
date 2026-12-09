// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.commands.arguments;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Arrays;
import java.util.Collection;
import net.minecraft.advancements.predicates.MinMaxBounds;
import net.minecraft.commands.CommandSourceStack;

public interface RangeArgument<T extends MinMaxBounds<?>> extends SerializableArgument.ContextFree<T> {
    static ArgumentType<MinMaxBounds.Ints> intRange() {
        return new Ints().toBrigadier();
    }

    static ArgumentType<MinMaxBounds.Doubles> floatRange() {
        return new Floats().toBrigadier();
    }

    public static class Ints implements RangeArgument<MinMaxBounds.Ints> {
        public static final SerializableArgument.Type<Ints> TYPE = SerializableArgument.singletonType(new Ints());

        @Override
        @SuppressWarnings({"unchecked", "rawtypes"})
        public SerializableArgument.Type type() {
            return TYPE;
        }

        private Ints() {
        }

        private static final Collection<String> EXAMPLES = Arrays.asList("0..5", "0", "-5", "-100..", "..100");

        public static MinMaxBounds.Ints getRange(CommandContext<CommandSourceStack> context, String name) {
            return context.getArgument(name, MinMaxBounds.Ints.class);
        }

        public MinMaxBounds.Ints parse(StringReader reader) throws CommandSyntaxException {
            return MinMaxBounds.Ints.fromReader(reader);
        }

        public Collection<String> getExamples() {
            return EXAMPLES;
        }
    }

    public static class Floats implements RangeArgument<MinMaxBounds.Doubles> {
        public static final SerializableArgument.Type<Floats> TYPE = SerializableArgument.singletonType(new Floats());

        @Override
        @SuppressWarnings({"unchecked", "rawtypes"})
        public SerializableArgument.Type type() {
            return TYPE;
        }

        private Floats() {
        }

        private static final Collection<String> EXAMPLES = Arrays.asList("0..5.2", "0", "-5.4", "-100.76..", "..100");

        public static MinMaxBounds.Doubles getRange(CommandContext<CommandSourceStack> context, String name) {
            return context.getArgument(name, MinMaxBounds.Doubles.class);
        }

        public MinMaxBounds.Doubles parse(StringReader reader) throws CommandSyntaxException {
            return MinMaxBounds.Doubles.fromReader(reader);
        }

        public Collection<String> getExamples() {
            return EXAMPLES;
        }
    }
}
