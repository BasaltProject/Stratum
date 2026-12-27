package org.basaltmc.stratum.mods;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Server happenings, forwarded to each loader's own events. A {@code false} result cancels the action. */
public interface ServerHooks {
    default void starting(MinecraftServer server) {}

    default void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context) {}

    default void started(MinecraftServer server) {}

    default void stopping(MinecraftServer server) {}

    default void stopped(MinecraftServer server) {}

    default void tickStart(MinecraftServer server) {}

    default void tickEnd(MinecraftServer server) {}

    default void levelLoad(MinecraftServer server, ServerLevel level) {}

    default void playerJoin(ServerPlayer player) {}

    default void playerLeave(ServerPlayer player) {}

    default void playerRespawn(ServerPlayer player, boolean fromEnd) {}

    default void playerChangedDimension(ServerPlayer player, ServerLevel from) {}

    default boolean chat(ServerPlayer player, String message) {
        return true;
    }

    default boolean breakBlock(ServerPlayer player, ServerLevel level, BlockPos pos, BlockState state) {
        return true;
    }

    default void blockBroken(ServerPlayer player, ServerLevel level, BlockPos pos, BlockState state) {}

    default boolean placeBlock(ServerPlayer player, ServerLevel level, BlockPos pos, BlockState state, BlockState against) {
        return true;
    }

    default boolean useBlock(ServerPlayer player, InteractionHand hand, BlockHitResult hit) {
        return true;
    }

    default boolean attackBlock(ServerPlayer player, BlockPos pos, net.minecraft.core.Direction face) {
        return true;
    }

    default boolean useItem(ServerPlayer player, InteractionHand hand) {
        return true;
    }

    default boolean useEntity(ServerPlayer player, InteractionHand hand, Entity target) {
        return true;
    }

    default boolean attackEntity(ServerPlayer player, Entity target) {
        return true;
    }

    default boolean damage(LivingEntity victim, DamageSource source, float amount) {
        return true;
    }

    default void death(LivingEntity victim, DamageSource source) {}

    default void entityJoin(Entity entity, ServerLevel level) {}
}
