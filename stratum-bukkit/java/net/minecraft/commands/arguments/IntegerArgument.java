// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.commands.arguments;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.advancements.predicates.MinMaxBounds;
public class IntegerArgument extends BrigadierWrapperArgument<Integer, IntegerArgumentType> {
    public static final SerializableArgument.Type<IntegerArgument> TYPE = null;
    public IntegerArgument(MinMaxBounds.Bounds<Integer> bounds) {
        super(org.basaltmc.stratum.bukkit.facade.NmsStub.nul());
    }
    public SerializableArgument.Type<IntegerArgument> type() {
        throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.commands.arguments.IntegerArgument#type");
    }
    public static ArgumentType<Integer> integer(MinMaxBounds.Bounds<Integer> bounds) {
        return IntegerArgumentType.integer(bounds.min().orElse(Integer.MIN_VALUE), bounds.max().orElse(Integer.MAX_VALUE));
    }
    public static ArgumentType<Integer> integer() {
        return IntegerArgumentType.integer();
    }
    public static ArgumentType<Integer> integer(int min) {
        return IntegerArgumentType.integer(min);
    }
    public static ArgumentType<Integer> integer(int min, int max) {
        return IntegerArgumentType.integer(min, max);
    }
    public static int getInteger(CommandContext<?> context, String name) {
        return context.getArgument(name, Integer.class);
    }
}
