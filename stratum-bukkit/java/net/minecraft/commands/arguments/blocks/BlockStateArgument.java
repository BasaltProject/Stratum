// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.commands.arguments.blocks;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.suggestions.SuggestionContext;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Arrays;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.registries.Registries;

public class BlockStateArgument implements SerializableArgument.ContextFree<BlockInput> {
    public static final SerializableArgument.Type<BlockStateArgument> TYPE = new SerializableArgument.Type<>(null, null);

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public SerializableArgument.Type type() {
        return TYPE;
    }

    private static final Collection<String> EXAMPLES = Arrays.asList("stone", "minecraft:stone", "stone[foo=bar]", "foo{bar=baz}");
    private final net.minecraft.core.HolderLookup<net.minecraft.world.level.block.Block> blocks;

    public BlockStateArgument(CommandBuildContext context) {
        this.blocks = context.lookupOrThrow(Registries.BLOCK);
    }

    public static ArgumentType<BlockInput> block(CommandBuildContext context) {
        return new BlockStateArgument(context).toBrigadier();
    }

    public BlockInput parse(StringReader reader) throws CommandSyntaxException {
        BlockStateParser.BlockResult result = BlockStateParser.parseForBlock(blocks, reader, true);
        return new BlockInput(result.blockState(), result.properties().keySet(), result.nbt());
    }

    public static BlockInput getBlock(CommandContext<CommandSourceStack> context, String name) {
        return context.getArgument(name, BlockInput.class);
    }

    public CompletableFuture<Suggestions> listSuggestions(CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) {
        return BlockStateParser.fillSuggestions(blocks, builder, false, true);
    }

    public Collection<String> getExamples() {
        return EXAMPLES;
    }
}
