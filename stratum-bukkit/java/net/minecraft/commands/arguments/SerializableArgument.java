// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.commands.arguments;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.serialization.MapCodec;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.commands.ParseContext;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public interface SerializableArgument<T> {
    T parse(StringReader reader, ParseContext context) throws CommandSyntaxException;

    default CompletableFuture<Suggestions> listSuggestions(CommandContext<? extends SuggestionContext> context,
        SuggestionsBuilder builder) throws CommandSyntaxException {
        return Suggestions.empty();
    }

    Type<? extends SerializableArgument<T>> type();

    default ArgumentType<T> toBrigadier() {
        return new ContextfulBrigadierWrapper<>(this);
    }

    default Collection<String> getExamples() {
        return List.of();
    }

    static <T> BrigadierWrapper<T> castOrThrow(ArgumentType<T> original) {
        if (original instanceof BrigadierWrapper<T> wrapper) {
            return wrapper;
        }
        throw new UnsupportedOperationException("Invalid argument type: " + original);
    }

    static <T> SerializableArgument<T> unwrapOrThrow(ArgumentType<T> original) {
        return castOrThrow(original).argument();
    }

    static <A extends SerializableArgument<?>> Type<A> singletonType(A instance) {
        return new Type<>(MapCodec.unit(instance), StreamCodec.unit(instance));
    }

    interface BrigadierWrapper<T> extends ArgumentType<T> {
        SerializableArgument<T> argument();

        @Override
        default Collection<String> getExamples() {
            return argument().getExamples();
        }

        @Override
        @SuppressWarnings("unchecked")
        default <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
            try {
                return argument().listSuggestions((CommandContext<? extends SuggestionContext>) (CommandContext<?>) context,
                    builder);
            } catch (CommandSyntaxException failure) {
                return Suggestions.empty();
            }
        }
    }

    interface ContextFree<T> extends SerializableArgument<T> {
        T parse(StringReader reader) throws CommandSyntaxException;

        @Override
        default T parse(StringReader reader, ParseContext context) throws CommandSyntaxException {
            return parse(reader);
        }

        @Override
        Type<? extends ContextFree<T>> type();

        @Override
        default ArgumentType<T> toBrigadier() {
            return new ContextFreeBrigadierWrapper<>(this);
        }
    }

    record ContextFreeBrigadierWrapper<T>(ContextFree<T> argument) implements BrigadierWrapper<T> {
        @Override
        public T parse(StringReader reader) throws CommandSyntaxException {
            return argument.parse(reader);
        }

        @Override
        public <S> T parse(StringReader reader, S source) throws CommandSyntaxException {
            return argument.parse(reader);
        }
    }

    record ContextfulBrigadierWrapper<T>(SerializableArgument<T> argument) implements BrigadierWrapper<T> {
        @Override
        public T parse(StringReader reader) throws CommandSyntaxException {
            return argument.parse(reader, null);
        }

        @Override
        public <S> T parse(StringReader reader, S source) throws CommandSyntaxException {
            return argument.parse(reader, source instanceof ParseContext context ? context : null);
        }
    }

    record Type<A extends SerializableArgument<?>>(MapCodec<A> codec,
        StreamCodec<? super RegistryFriendlyByteBuf, A> streamCodec) {
    }
}
