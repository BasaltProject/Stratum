package org.basaltmc.stratum.mods.fabric;

import com.mojang.brigadier.CommandDispatcher;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityLevelChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLevelEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.fabricmc.fabric.api.networking.v1.PacketSender;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.basaltmc.stratum.mods.ServerHooks;

/** Raises Fabric API's own events. */
final class FabricHooks implements ServerHooks {
    @Override
    public void starting(MinecraftServer server) {
        net.fabricmc.loader.impl.FabricLoaderImpl.INSTANCE.game = server;
        ServerLifecycleEvents.SERVER_STARTING.invoker().onServerStarting(server);
    }

    @Override
    public void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context) {
        CommandRegistrationCallback.EVENT.invoker().register(dispatcher, context, Commands.CommandSelection.DEDICATED);
    }

    @Override
    public void started(MinecraftServer server) {
        ServerLifecycleEvents.SERVER_STARTED.invoker().onServerStarted(server);
    }

    @Override
    public void stopping(MinecraftServer server) {
        ServerLifecycleEvents.SERVER_STOPPING.invoker().onServerStopping(server);
    }

    @Override
    public void stopped(MinecraftServer server) {
        ServerLifecycleEvents.SERVER_STOPPED.invoker().onServerStopped(server);
    }

    @Override
    public void tickStart(MinecraftServer server) {
        ServerTickEvents.START_SERVER_TICK.invoker().onStartTick(server);
        for (ServerLevel level : server.getAllLevels()) {
            ServerTickEvents.START_LEVEL_TICK.invoker().onStartTick(level);
        }
    }

    @Override
    public void tickEnd(MinecraftServer server) {
        for (ServerLevel level : server.getAllLevels()) {
            ServerTickEvents.END_LEVEL_TICK.invoker().onEndTick(level);
        }
        ServerTickEvents.END_SERVER_TICK.invoker().onEndTick(server);
    }

    @Override
    public void levelLoad(MinecraftServer server, ServerLevel level) {
        ServerLevelEvents.LOAD.invoker().onLevelLoad(server, level);
    }

    @Override
    public void playerJoin(ServerPlayer player) {
        ServerPlayConnectionEvents.JOIN.invoker().onPlayReady(player.connection, sender(), player.level().getServer());
    }

    @Override
    public void playerLeave(ServerPlayer player) {
        ServerPlayConnectionEvents.DISCONNECT.invoker().onPlayDisconnect(player.connection, player.level().getServer());
    }

    @Override
    public void playerRespawn(ServerPlayer player, boolean fromEnd) {
        ServerPlayerEvents.AFTER_RESPAWN.invoker().afterRespawn(player, player, fromEnd);
    }

    @Override
    public void playerChangedDimension(ServerPlayer player, ServerLevel from) {
        ServerEntityLevelChangeEvents.AFTER_PLAYER_CHANGE_LEVEL.invoker().afterChangeLevel(player, from,
            player.level());
    }

    @Override
    public boolean chat(ServerPlayer player, String message) {
        PlayerChatMessage signed = PlayerChatMessage.unsigned(player.getUUID(), message);
        ChatType.Bound type = ChatType.bind(ChatType.CHAT, player);
        if (!ServerMessageEvents.ALLOW_CHAT_MESSAGE.invoker().allowChatMessage(signed, player, type)) {
            return false;
        }
        ServerMessageEvents.CHAT_MESSAGE.invoker().onChatMessage(signed, player, type);
        return true;
    }

    @Override
    public boolean breakBlock(ServerPlayer player, ServerLevel level, BlockPos pos, BlockState state) {
        var entity = level.getBlockEntity(pos);
        if (PlayerBlockBreakEvents.BEFORE.invoker().beforeBlockBreak(level, player, pos, state, entity)) {
            return true;
        }
        PlayerBlockBreakEvents.CANCELED.invoker().onBlockBreakCanceled(level, player, pos, state, entity);
        return false;
    }

    @Override
    public void blockBroken(ServerPlayer player, ServerLevel level, BlockPos pos, BlockState state) {
        PlayerBlockBreakEvents.AFTER.invoker().afterBlockBreak(level, player, pos, state, level.getBlockEntity(pos));
    }

    @Override
    public boolean useBlock(ServerPlayer player, InteractionHand hand, BlockHitResult hit) {
        return UseBlockCallback.EVENT.invoker().interact(player, player.level(), hand, hit) == InteractionResult.PASS;
    }

    @Override
    public boolean attackBlock(ServerPlayer player, BlockPos pos, Direction face) {
        return AttackBlockCallback.EVENT.invoker().interact(player, player.level(), InteractionHand.MAIN_HAND, pos, face)
            == InteractionResult.PASS;
    }

    @Override
    public boolean useItem(ServerPlayer player, InteractionHand hand) {
        return UseItemCallback.EVENT.invoker().interact(player, player.level(), hand) == InteractionResult.PASS;
    }

    @Override
    public boolean useEntity(ServerPlayer player, InteractionHand hand, Entity target) {
        return UseEntityCallback.EVENT.invoker().interact(player, player.level(), hand, target, null)
            == InteractionResult.PASS;
    }

    @Override
    public boolean attackEntity(ServerPlayer player, Entity target) {
        return AttackEntityCallback.EVENT.invoker().interact(player, player.level(), InteractionHand.MAIN_HAND, target,
            null) == InteractionResult.PASS;
    }

    @Override
    public boolean damage(LivingEntity victim, DamageSource source, float amount) {
        return ServerLivingEntityEvents.ALLOW_DAMAGE.invoker().allowDamage(victim, source, amount);
    }

    @Override
    public void death(LivingEntity victim, DamageSource source) {
        ServerLivingEntityEvents.AFTER_DEATH.invoker().afterDeath(victim, source);
    }

    @Override
    public void entityJoin(Entity entity, ServerLevel level) {
        ServerEntityEvents.ENTITY_LOAD.invoker().onLoad(entity, level);
    }

    private static PacketSender sender() {
        return (PacketSender) java.lang.reflect.Proxy.newProxyInstance(PacketSender.class.getClassLoader(),
            new Class<?>[] {PacketSender.class}, (proxy, method, arguments) -> null);
    }
}
