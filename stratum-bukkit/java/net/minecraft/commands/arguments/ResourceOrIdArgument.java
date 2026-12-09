// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.commands.arguments;

import com.mojang.brigadier.ImmutableStringReader;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import net.minecraft.commands.ParseContext;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

public abstract class ResourceOrIdArgument<Raw, Value> implements SerializableArgument<Value> {
    static final Collection<String> EXAMPLES = java.util.List.of("foo", "foo:bar", "012", "{}", "true");
    public static final DynamicCommandExceptionType ERROR_FAILED_TO_PARSE = new DynamicCommandExceptionType(
        error -> Component.translatableEscape("argument.resource_or_id.failed_to_parse", error));
    public static final Dynamic2CommandExceptionType ERROR_NO_SUCH_ELEMENT = new Dynamic2CommandExceptionType(
        (id, registry) -> Component.translatableEscape("argument.resource_or_id.no_such_element", id, registry));
    public static final DynamicOps<Tag> OPS = net.minecraft.nbt.NbtOps.INSTANCE;
    private final ResourceKey<? extends Registry<Raw>> registryKey;
    private final Codec<Raw> codec;

    protected ResourceOrIdArgument(ResourceKey<? extends Registry<Raw>> registryKey, Codec<Raw> codec) {
        this.registryKey = registryKey;
        this.codec = codec;
    }

    @Override
    public Value parse(StringReader reader, ParseContext context) throws CommandSyntaxException {
        return convert(context, parseHolder(reader));
    }

    private Holder<Raw> parseHolder(StringReader reader) throws CommandSyntaxException {
        HolderLookup.Provider registries = org.basaltmc.stratum.bukkit.facade.ServerAccess.registries();
        reader.skipWhitespace();
        ImmutableStringReader at = reader;
        if (reader.canRead() && "{[\"'".indexOf(reader.peek()) >= 0) {
            Tag value = TagParser.create(OPS).parseAsArgument(reader);
            return Holder.direct(codec.parse(registries.createSerializationContext(OPS), value)
                .getOrThrow(message -> ERROR_FAILED_TO_PARSE.createWithContext(at, message)));
        }
        Identifier id = Identifier.readNonEmpty(reader);
        ResourceKey<Raw> key = ResourceKey.create(registryKey, id);
        return registries.lookupOrThrow(registryKey).get(key)
            .orElseThrow(() -> ERROR_NO_SUCH_ELEMENT.createWithContext(at, id, registryKey.identifier()));
    }

    protected abstract Value convert(ParseContext context, Holder<Raw> raw) throws CommandSyntaxException;

    @Override
    public CompletableFuture<Suggestions> listSuggestions(CommandContext<? extends SuggestionContext> context,
        SuggestionsBuilder builder) {
        return SharedSuggestionProvider.listSuggestions(context, builder, registryKey,
            SharedSuggestionProvider.ElementSuggestionType.ELEMENTS);
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }

    public abstract static class Simple<Value> extends ResourceOrIdArgument<Value, Holder<Value>> {
        public Simple(ResourceKey<? extends Registry<Value>> registryKey, Codec<Value> codec) {
            super(registryKey, codec);
        }

        @Override
        protected Holder<Value> convert(ParseContext context, Holder<Value> raw) {
            return raw;
        }

        @SuppressWarnings("unchecked")
        protected static <T> Holder<T> getResource(CommandContext<?> context, String name) {
            return context.getArgument(name, Holder.class);
        }
    }
}
