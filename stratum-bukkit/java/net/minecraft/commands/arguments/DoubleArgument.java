// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.commands.arguments;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.advancements.predicates.MinMaxBounds;
public class DoubleArgument extends BrigadierWrapperArgument<Double, DoubleArgumentType> {
    public static final SerializableArgument.Type<DoubleArgument> TYPE = null;
    public DoubleArgument(MinMaxBounds.Bounds<Double> bounds) {
        super(org.basaltmc.stratum.bukkit.facade.NmsStub.nul());
    }
    public SerializableArgument.Type<DoubleArgument> type() {
        throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.commands.arguments.DoubleArgument#type");
    }
    public static ArgumentType<Double> doubleArg() {
        return DoubleArgumentType.doubleArg();
    }
    public static ArgumentType<Double> doubleArg(double min) {
        return DoubleArgumentType.doubleArg(min);
    }
    public static ArgumentType<Double> doubleArg(double min, double max) {
        return DoubleArgumentType.doubleArg(min, max);
    }
    public static double getDouble(CommandContext<?> context, String name) {
        return context.getArgument(name, Double.class);
    }
}
