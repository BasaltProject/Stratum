// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.server.commands;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.numbers.NumberFormat;
public class ScoreboardCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context) {
        org.basaltmc.stratum.bukkit.facade.NativeCommands.delegate(dispatcher, "scoreboard");
    }
    public interface NumberFormatCommandExecutor {
        int run(CommandContext<CommandSourceStack> context, NumberFormat format) throws CommandSyntaxException;
    }
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
    }
}
