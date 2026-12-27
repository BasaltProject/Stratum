// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.commands.arguments;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.context.CommandContext;
public class BooleanArgument extends BrigadierWrapperArgument<Boolean, BoolArgumentType> {
    public static final BooleanArgument INSTANCE = null;
    public static final SerializableArgument.Type<BooleanArgument> TYPE = null;
    private BooleanArgument() {
        super(org.basaltmc.stratum.bukkit.facade.NmsStub.nul());
    }
    public SerializableArgument.Type<BooleanArgument> type() {
        throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.commands.arguments.BooleanArgument#type");
    }
    public static ArgumentType<Boolean> bool() {
        return BoolArgumentType.bool();
    }
    public static boolean getBool(CommandContext<?> context, String name) {
        return context.getArgument(name, Boolean.class);
    }
}
