// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.commands.synchronization;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.arguments.AngleArgument;
import net.minecraft.commands.arguments.CompoundTagArgument;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.GameModeArgument;
import net.minecraft.commands.arguments.HexColorArgument;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.commands.arguments.MessageArgument;
import net.minecraft.commands.arguments.NbtPathArgument;
import net.minecraft.commands.arguments.ObjectiveArgument;
import net.minecraft.commands.arguments.ObjectiveCriteriaArgument;
import net.minecraft.commands.arguments.OperationArgument;
import net.minecraft.commands.arguments.ScoreHolderArgument;
import net.minecraft.commands.arguments.TeamArgument;
import net.minecraft.commands.arguments.RangeArgument;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.commands.arguments.ResourceOrTagArgument;
import net.minecraft.commands.arguments.ResourceOrTagKeyArgument;
import net.minecraft.commands.arguments.ResourceKeyArgument;
import net.minecraft.commands.arguments.ScoreboardSlotArgument;
import net.minecraft.commands.arguments.TeamColorArgument;
import net.minecraft.commands.arguments.TimeArgument;
import net.minecraft.commands.arguments.UuidArgument;
import net.minecraft.commands.arguments.blocks.BlockStateArgument;
import net.minecraft.commands.arguments.item.ItemArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.commands.arguments.coordinates.ColumnPosArgument;
import net.minecraft.commands.arguments.coordinates.RotationArgument;
import net.minecraft.commands.arguments.coordinates.Vec2Argument;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.commands.synchronization.brigadier.DoubleArgumentInfo;
import net.minecraft.commands.synchronization.brigadier.FloatArgumentInfo;
import net.minecraft.commands.synchronization.brigadier.IntegerArgumentInfo;
import net.minecraft.commands.synchronization.brigadier.LongArgumentInfo;
import net.minecraft.core.Registry;

public class ArgumentTypeInfos {
    private static final Map<Class<?>, ArgumentTypeInfo<?, ?>> kByClass = new HashMap<>();
    private static final ArgumentTypeInfo<?, ?>[] kById = new ArgumentTypeInfo<?, ?>[63];
    private static final ArgumentTypeInfo<?, ?>[] kStrings = new ArgumentTypeInfo<?, ?>[3];

    static {
        add(4, BoolArgumentType.class, SingletonArgumentInfo.contextFree(BoolArgumentType::bool));
        add(15, FloatArgumentType.class, new FloatArgumentInfo());
        add(11, DoubleArgumentType.class, new DoubleArgumentInfo());
        add(24, IntegerArgumentType.class, new IntegerArgumentInfo());
        add(29, LongArgumentType.class, new LongArgumentInfo());
        add(12, EntityArgument.class, new EntityArgument.Info());
        add(1, BlockPosArgument.class, SingletonArgumentInfo.contextFree(BlockPosArgument::blockPos));
        add(5, ColumnPosArgument.class, SingletonArgumentInfo.contextFree(ColumnPosArgument::columnPos));
        add(61, Vec3Argument.class, SingletonArgumentInfo.contextFree(Vec3Argument::vec3));
        add(60, Vec2Argument.class, SingletonArgumentInfo.contextFree(Vec2Argument::vec2));
        add(3, BlockStateArgument.class, SingletonArgumentInfo.contextAware(BlockStateArgument::block));
        add(28, ItemArgument.class, SingletonArgumentInfo.contextAware(ItemArgument::item));
        add(55, TeamColorArgument.class, SingletonArgumentInfo.contextFree(TeamColorArgument::teamColor));
        add(22, HexColorArgument.class, SingletonArgumentInfo.contextFree(HexColorArgument::hexColor));
        add(33, MessageArgument.class, SingletonArgumentInfo.contextFree(MessageArgument::message));
        add(34, CompoundTagArgument.class, SingletonArgumentInfo.contextFree(CompoundTagArgument::compoundTag));
        add(35, NbtPathArgument.class, SingletonArgumentInfo.contextFree(NbtPathArgument::nbtPath));
        add(37, ObjectiveArgument.class, SingletonArgumentInfo.contextFree(ObjectiveArgument::objective));
        add(38, ObjectiveCriteriaArgument.class, SingletonArgumentInfo.contextFree(ObjectiveCriteriaArgument::criteria));
        add(48, ScoreHolderArgument.class, new ScoreHolderArgument.Info());
        add(54, TeamArgument.class, SingletonArgumentInfo.contextFree(TeamArgument::team));
        add(39, OperationArgument.class, SingletonArgumentInfo.contextFree(OperationArgument::operation));
        add(0, AngleArgument.class, SingletonArgumentInfo.contextFree(AngleArgument::angle));
        add(47, RotationArgument.class, SingletonArgumentInfo.contextFree(RotationArgument::rotation));
        add(49, ScoreboardSlotArgument.class, SingletonArgumentInfo.contextFree(ScoreboardSlotArgument::displaySlot));
        add(44, IdentifierArgument.class, SingletonArgumentInfo.contextFree(IdentifierArgument::id));
        add(13, EntityAnchorArgument.class, SingletonArgumentInfo.contextFree(EntityAnchorArgument::anchor));
        add(23, RangeArgument.Ints.class, SingletonArgumentInfo.contextFree(RangeArgument::intRange));
        add(16, RangeArgument.Floats.class, SingletonArgumentInfo.contextFree(RangeArgument::floatRange));
        add(19, GameModeArgument.class, SingletonArgumentInfo.contextFree(GameModeArgument::gameMode));
        add(58, TimeArgument.class, new TimeArgument.Info());
        add(45, ResourceOrTagArgument.class, new ResourceOrTagArgument.Info<>());
        add(43, ResourceArgument.class, new ResourceArgument.Info<>());
        add(59, UuidArgument.class, SingletonArgumentInfo.contextFree(UuidArgument::uuid));
        kStrings[0] = SingletonArgumentInfo.contextFree(StringArgumentType::word);
        kStrings[1] = SingletonArgumentInfo.contextFree(StringArgumentType::string);
        kStrings[2] = SingletonArgumentInfo.contextFree(StringArgumentType::greedyString);
        kById[62] = kStrings[0];
        kById[42] = kStrings[1];
        kById[20] = kStrings[2];
        for (int id = 0; id < kById.length; id++) {
            if (kById[id] == null) {
                kById[id] = new OpaqueArgumentInfo(id == 46);
            }
        }
    }

    private static void add(int id, Class<?> type, ArgumentTypeInfo<?, ?> info) {
        kById[id] = info;
        kByClass.put(type, info);
    }

    public static ArgumentTypeInfo<?, ?> bootstrap(Registry<ArgumentTypeInfo<?, ?>> registry) {
        return kById[59];
    }

    public static boolean isClassRecognized(Class<?> cls) {
        return kByClass.containsKey(cls);
    }

    private static Object unwrap(ArgumentType<?> argumentType) {
        return argumentType instanceof SerializableArgument.BrigadierWrapper<?> wrapper ? wrapper.argument() : argumentType;
    }

    public static ArgumentTypeInfo<?, ?> byClass(ArgumentType<?> argumentType) {
        if (argumentType instanceof StringArgumentType string) {
            return kStrings[string.getType().ordinal()];
        }
        ArgumentTypeInfo<?, ?> info = kByClass.get(unwrap(argumentType).getClass());
        if (info == null) {
            throw new IllegalArgumentException("Unrecognized argument type " + argumentType);
        }
        return info;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static ArgumentTypeInfo.Template<?> unpack(ArgumentType<?> argumentType) {
        return ((ArgumentTypeInfo) byClass(argumentType)).unpack(unwrap(argumentType));
    }

    public static ArgumentType<?> toBrigadier(Object argument) {
        return argument instanceof SerializableArgument<?> serializable ? serializable.toBrigadier() : (ArgumentType<?>) argument;
    }

    public static int idOf(ArgumentTypeInfo<?, ?> info) {
        for (int id = 0; id < kById.length; id++) {
            if (kById[id] == info) {
                return id;
            }
        }
        throw new IllegalArgumentException("Argument type info is not registered: " + info);
    }

    public static ArgumentTypeInfo<?, ?> byId(int id) {
        return id >= 0 && id < kById.length ? kById[id] : null;
    }
}
