// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.commands.arguments;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
public abstract class StringArgument extends BrigadierWrapperArgument<String, StringArgumentType> {
    public abstract SerializableArgument.Type<? extends StringArgument> type();
    private StringArgument(StringArgumentType type) {
        super(org.basaltmc.stratum.bukkit.facade.NmsStub.nul());
    }
    public static ArgumentType<String> word() {
        return StringArgumentType.word();
    }
    public static ArgumentType<String> string() {
        return StringArgumentType.string();
    }
    public static ArgumentType<String> greedyString() {
        return StringArgumentType.greedyString();
    }
    public static String getString(CommandContext<?> context, String name) {
        return context.getArgument(name, String.class);
    }
    public static class Greedy extends StringArgument {
        public static final StringArgument.Greedy INSTANCE = null;
        public static final SerializableArgument.Type<StringArgument.Greedy> TYPE = null;
        private Greedy() {
            super((com.mojang.brigadier.arguments.StringArgumentType) null);
        }
        public SerializableArgument.Type<StringArgument.Greedy> type() {
            throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.commands.arguments.StringArgument.Greedy#type");
        }
    }
    public static class Quoted extends StringArgument {
        public static final StringArgument.Quoted INSTANCE = null;
        public static final SerializableArgument.Type<StringArgument.Quoted> TYPE = null;
        private Quoted() {
            super((com.mojang.brigadier.arguments.StringArgumentType) null);
        }
        public SerializableArgument.Type<StringArgument.Quoted> type() {
            throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.commands.arguments.StringArgument.Quoted#type");
        }
    }
    public static class Word extends StringArgument {
        public static final StringArgument.Word INSTANCE = null;
        public static final SerializableArgument.Type<StringArgument.Word> TYPE = null;
        private Word() {
            super((com.mojang.brigadier.arguments.StringArgumentType) null);
        }
        public SerializableArgument.Type<StringArgument.Word> type() {
            throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.commands.arguments.StringArgument.Word#type");
        }
    }
}
