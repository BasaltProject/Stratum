// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.world.level.storage.loot.predicates;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.function.Predicate;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootContextUser;
import java.util.Set;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.context.ContextKey;
import net.minecraft.util.context.ContextKeySet;
import net.minecraft.world.level.storage.loot.Validatable;
import net.minecraft.world.level.storage.loot.ValidationContext;
public interface LootItemCondition extends LootContextUser, Predicate<LootContext>, Validatable {
    Codec<LootItemCondition> DIRECT_CODEC = org.basaltmc.stratum.bukkit.facade.LazyCodecs.codec(net.minecraft.world.level.storage.loot.predicates.LootItemCondition.class, "DIRECT_CODEC");
    Codec<Holder<LootItemCondition>> CODEC = org.basaltmc.stratum.bukkit.facade.LazyCodecs.codec(net.minecraft.world.level.storage.loot.predicates.LootItemCondition.class, "CODEC");
    Codec<HolderSet<LootItemCondition>> LIST_CODEC = org.basaltmc.stratum.bukkit.facade.LazyCodecs.codec(net.minecraft.world.level.storage.loot.predicates.LootItemCondition.class, "LIST_CODEC");
    MapCodec<? extends LootItemCondition> codec();
    public interface Builder {
        LootItemCondition build();
        default Builder invert() {
            return InvertedLootItemCondition.invert(this);
        }
        default AnyOfCondition.Builder or(Builder other) {
            return AnyOfCondition.anyOf(this, other);
        }
        default AllOfCondition.Builder and(Builder other) {
            return AllOfCondition.allOf(this, other);
        }
    }
    default Boolean constantValue(LootItemCondition.ConstantConditionEvaluationContext context) {
        throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.world.level.storage.loot.predicates.LootItemCondition#constantValue");
    }
    default Boolean validateConstantConditions(ValidationContext context) {
        throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.world.level.storage.loot.predicates.LootItemCondition#validateConstantConditions");
    }
    default boolean canPass(ValidationContext context) {
        return false;
    }
    class AlwaysFalseWarning implements ProblemReporter.Warning {
        public AlwaysFalseWarning(ContextKeySet contextKeySet) {
            
        }
        public String description() {
            throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.world.level.storage.loot.predicates.LootItemCondition.AlwaysFalseWarning#description");
        }
    }
    class AlwaysTrueWarning implements ProblemReporter.Warning {
        public AlwaysTrueWarning(ContextKeySet contextKeySet) {
            
        }
        public String description() {
            throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.world.level.storage.loot.predicates.LootItemCondition.AlwaysTrueWarning#description");
        }
    }
    record ConstantConditionEvaluationContext(Set<LootItemCondition> visitedObjects, ContextKeySet contextKeySet) {
        public static LootItemCondition.ConstantConditionEvaluationContext create(ValidationContext validationContext) {
            throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.world.level.storage.loot.predicates.LootItemCondition.ConstantConditionEvaluationContext#create");
        }
        public boolean push(LootItemCondition condition) {
            throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.world.level.storage.loot.predicates.LootItemCondition.ConstantConditionEvaluationContext#push");
        }
        public void pop(LootItemCondition condition) {
            throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.world.level.storage.loot.predicates.LootItemCondition.ConstantConditionEvaluationContext#pop");
        }
    }
    interface ContextUser extends LootItemCondition {
        MapCodec<? extends LootItemCondition.ContextUser> codec();
        Set<ContextKey<?>> requiredContextParams();
        default Boolean constantValue(LootItemCondition.ConstantConditionEvaluationContext context) {
            throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.world.level.storage.loot.predicates.LootItemCondition.ContextUser#constantValue");
        }
    }
}
