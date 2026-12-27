// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.commands.arguments;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.advancements.predicates.MinMaxBounds;
public class LongArgument extends BrigadierWrapperArgument<Long, LongArgumentType> {
    public static final SerializableArgument.Type<LongArgument> TYPE = null;
    public LongArgument(MinMaxBounds.Bounds<Long> bounds) {
        super(org.basaltmc.stratum.bukkit.facade.NmsStub.nul());
    }
    public SerializableArgument.Type<LongArgument> type() {
        throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.commands.arguments.LongArgument#type");
    }
    public static ArgumentType<Long> longArg(MinMaxBounds.Bounds<Long> bounds) {
        return LongArgumentType.longArg(bounds.min().orElse(Long.MIN_VALUE), bounds.max().orElse(Long.MAX_VALUE));
    }
    public static ArgumentType<Long> longArg() {
        return LongArgumentType.longArg();
    }
    public static ArgumentType<Long> longArg(long min) {
        return LongArgumentType.longArg(min);
    }
    public static ArgumentType<Long> longArg(long min, long max) {
        return LongArgumentType.longArg(min, max);
    }
    public static long getLong(CommandContext<?> context, String name) {
        return context.getArgument(name, Long.class);
    }
}
