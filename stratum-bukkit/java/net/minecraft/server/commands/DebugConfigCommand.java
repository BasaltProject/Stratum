// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.server.commands;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
public class DebugConfigCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context) {
        org.basaltmc.stratum.bukkit.facade.NativeCommands.delegate(dispatcher, "debugconfig");
    }
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
    }
}
