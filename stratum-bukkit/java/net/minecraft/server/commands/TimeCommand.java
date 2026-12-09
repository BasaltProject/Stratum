// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.server.commands;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.Holder;
import net.minecraft.world.clock.WorldClock;
import net.minecraft.commands.suggestions.SuggestionContext;
public class TimeCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context) {
        org.basaltmc.stratum.bukkit.facade.NativeCommands.delegate(dispatcher, "time");
    }
    interface ClockGetter {
        Holder<WorldClock> getClock(CommandContext<CommandSourceStack> context) throws CommandSyntaxException;
            TimeCommand.ClockGetter FOR_LEVEL_DEFAULT = null;
        static TimeCommand.ClockGetter fromContext(String name) {
            throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.server.commands.TimeCommand.ClockGetter#fromContext");
        }
        default Holder<WorldClock> getClockForSuggestions(CommandContext<? extends SuggestionContext> context) throws CommandSyntaxException {
            throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.server.commands.TimeCommand.ClockGetter#getClockForSuggestions");
        }
}
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
    }
}
