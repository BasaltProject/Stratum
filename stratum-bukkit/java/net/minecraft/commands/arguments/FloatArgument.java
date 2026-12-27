// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.commands.arguments;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.advancements.predicates.MinMaxBounds;
public class FloatArgument extends BrigadierWrapperArgument<Float, FloatArgumentType> {
    public static final SerializableArgument.Type<FloatArgument> TYPE = null;
    public FloatArgument(MinMaxBounds.Bounds<Float> bounds) {
        super(org.basaltmc.stratum.bukkit.facade.NmsStub.nul());
    }
    public SerializableArgument.Type<FloatArgument> type() {
        throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.commands.arguments.FloatArgument#type");
    }
    public static ArgumentType<Float> floatArg() {
        return FloatArgumentType.floatArg();
    }
    public static ArgumentType<Float> floatArg(float min) {
        return FloatArgumentType.floatArg(min);
    }
    public static ArgumentType<Float> floatArg(float min, float max) {
        return FloatArgumentType.floatArg(min, max);
    }
    public static float getFloat(CommandContext<?> context, String name) {
        return context.getArgument(name, Float.class);
    }
}
