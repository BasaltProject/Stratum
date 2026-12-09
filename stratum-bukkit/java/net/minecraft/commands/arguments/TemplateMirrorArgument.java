// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.commands.arguments;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.world.level.block.Mirror;
public class TemplateMirrorArgument extends StringRepresentableArgument<Mirror> {
    public static final SerializableArgument.Type<TemplateMirrorArgument> TYPE = SerializableArgument.singletonType(new TemplateMirrorArgument());

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public SerializableArgument.Type type() {
        return TYPE;
    }

    private TemplateMirrorArgument() {
        super(null, Mirror::values);
    }
    public static StringRepresentableArgument<Mirror> templateMirror() {
        return new TemplateMirrorArgument();
    }
    public static Mirror getMirror(CommandContext<CommandSourceStack> context, String name) {
        return context.getArgument(name, Mirror.class);
    }
}
