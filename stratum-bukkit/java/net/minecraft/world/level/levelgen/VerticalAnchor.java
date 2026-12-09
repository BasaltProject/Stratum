// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.world.level.levelgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import java.util.Locale;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.dimension.DimensionType;

public record VerticalAnchor(VerticalAnchor.Type type, int offset) {
    public static final Codec<VerticalAnchor> CODEC = Codec.PASSTHROUGH.comapFlatMap(VerticalAnchor::read,
        anchor -> anchor.write(com.mojang.serialization.JsonOps.INSTANCE));

    public static VerticalAnchor absolute(int value) {
        return new VerticalAnchor(Type.ABSOLUTE, value);
    }

    public static VerticalAnchor aboveBottom(int offset) {
        return new VerticalAnchor(Type.ABOVE_BOTTOM, offset);
    }

    public static VerticalAnchor belowTop(int offset) {
        return new VerticalAnchor(Type.BELOW_TOP, offset);
    }

    public static VerticalAnchor bottom() {
        return aboveBottom(0);
    }

    public static VerticalAnchor top() {
        return belowTop(0);
    }

    public static VerticalAnchor relativeToSeaLevel(int offset) {
        return new VerticalAnchor(Type.RELATIVE_TO_SEA_LEVEL, offset);
    }

    public static VerticalAnchor seaLevel() {
        return relativeToSeaLevel(0);
    }

    public int resolveY(VerticalAnchor.Context context) {
        return switch (type) {
            case ABSOLUTE -> offset;
            case ABOVE_BOTTOM -> context.minY() + offset;
            case BELOW_TOP -> context.maxY() - offset;
            case RELATIVE_TO_SEA_LEVEL -> context.seaLevel() + offset;
        };
    }

    @Override
    public String toString() {
        return type.getSerializedName() + " " + offset;
    }

    private static DataResult<VerticalAnchor> read(Dynamic<?> input) {
        for (Type type : Type.values()) {
            var value = input.get(type.getSerializedName()).result();
            if (value.isPresent()) {
                return value.get().asNumber().flatMap(number -> {
                    int offset = number.intValue();
                    return offset < DimensionType.MIN_Y || offset > DimensionType.MAX_Y
                        ? DataResult.error(() -> "Anchor out of range: " + offset)
                        : DataResult.success(new VerticalAnchor(type, offset));
                });
            }
        }
        return DataResult.error(() -> "Unknown vertical anchor");
    }

    private <T> Dynamic<T> write(com.mojang.serialization.DynamicOps<T> ops) {
        return new Dynamic<>(ops, ops.createMap(java.util.Map.of(ops.createString(type.getSerializedName()), ops.createInt(offset))));
    }

    public record Context(int minY, int height, int seaLevel) {
        public static VerticalAnchor.Context from(LevelAccessor level) {
            return new Context(level.getMinY(), level.getHeight(), level.getSeaLevel());
        }

        public static VerticalAnchor.Context from(ChunkGenerator generator, LevelHeightAccessor heightAccessor) {
            return new Context(Math.max(heightAccessor.getMinY(), generator.getMinY()),
                Math.min(heightAccessor.getHeight(), generator.getGenDepth()), generator.getSeaLevel());
        }

        public int maxY() {
            return minY + height - 1;
        }
    }

    public enum Type implements StringRepresentable {
        ABSOLUTE, ABOVE_BOTTOM, BELOW_TOP, RELATIVE_TO_SEA_LEVEL;

        public static final Codec<VerticalAnchor.Type> CODEC = StringRepresentable.fromEnum(Type::values);

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }
}
