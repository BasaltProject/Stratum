// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.world.level.storage.loot.predicates;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import com.mojang.serialization.MapCodec;
import java.util.Set;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
public record EnvironmentAttributeCheck<Value>(EnvironmentAttribute<Value> attribute, Value value) implements LootItemCondition, LootItemCondition.ContextUser {
    public static final MapCodec<EnvironmentAttributeCheck<?>> MAP_CODEC = org.basaltmc.stratum.bukkit.facade.LazyCodecs.mapCodec(net.minecraft.world.level.storage.loot.predicates.EnvironmentAttributeCheck.class, "MAP_CODEC");
    public MapCodec<EnvironmentAttributeCheck<Value>> codec() {
        return (com.mojang.serialization.MapCodec) MAP_CODEC;
    }
    public Set<ContextKey<?>> getRequiredParams() {
        return attribute.isPositional() ? Set.of(LootContextParams.ORIGIN) : Set.of();
    }
    public boolean test(LootContext context) {
        return value.equals(context.getLevel().environmentAttributes().getValue(context, attribute));
    }
    public static <Value> LootItemCondition.Builder environmentAttribute(EnvironmentAttribute<Value> attribute, Value value) {
        return () -> new EnvironmentAttributeCheck<>(attribute, value);


    }
    public Set<ContextKey<?>> requiredContextParams() {
        throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.world.level.storage.loot.predicates.EnvironmentAttributeCheck#requiredContextParams");
    }
    public void validate(ValidationContext context) {
    }
}
