// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.commands.arguments;
import net.minecraft.commands.suggestions.SuggestionContext;

import com.mojang.brigadier.LiteralMessage;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Arrays;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.world.scores.PlayerTeam;

public class TeamArgument implements SerializableArgument.ContextFree<String> {
    public static final SerializableArgument.Type<TeamArgument> TYPE = SerializableArgument.singletonType(new TeamArgument());

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public SerializableArgument.Type type() {
        return TYPE;
    }

    private TeamArgument() {
    }

    private static final Collection<String> EXAMPLES = Arrays.asList("foo", "123");
    private static final DynamicCommandExceptionType ERROR_TEAM_NOT_FOUND = new DynamicCommandExceptionType(name -> new LiteralMessage("Unknown team '" + name + "'"));

    public static ArgumentType<String> team() {
        return new TeamArgument().toBrigadier();
    }

    public static PlayerTeam getTeam(CommandContext<CommandSourceStack> context, String name) throws CommandSyntaxException {
        String id = context.getArgument(name, String.class);
        PlayerTeam team = context.getSource().getServer().getScoreboard().getPlayerTeam(id);
        if (team == null) {
            throw ERROR_TEAM_NOT_FOUND.create(id);
        }
        return team;
    }

    public String parse(StringReader reader) throws CommandSyntaxException {
        return reader.readUnquotedString();
    }

    public CompletableFuture<Suggestions> listSuggestions(CommandContext<? extends SuggestionContext> contextBuilder, SuggestionsBuilder builder) {
        if (contextBuilder.getSource() instanceof CommandSourceStack source) {
            source.getServer().getScoreboard().getTeamNames().stream()
                .filter(each -> each.startsWith(builder.getRemaining())).forEach(builder::suggest);
        }
        return builder.buildFuture();
    }

    public Collection<String> getExamples() {
        return EXAMPLES;
    }
}
