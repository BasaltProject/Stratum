package org.basaltmc.stratum.mods.neoforge;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.fml.config.ConfigTracker;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.common.util.BlockSnapshot;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.ServerChatEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.basaltmc.stratum.mods.ServerHooks;

/** Raises NeoForge's own events on its game bus. */
final class NeoForgeHooks implements ServerHooks {
    @Override
    public void starting(MinecraftServer server) {
        publish(server);
        ConfigTracker.INSTANCE.loadConfigs(ModConfig.Type.SYNCED, FMLPaths.CONFIGDIR.get());
        NeoForge.EVENT_BUS.post(new ServerAboutToStartEvent(server));
        NeoForge.EVENT_BUS.post(new ServerStartingEvent(server));
    }

    @Override
    public void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context) {
        NeoForge.EVENT_BUS.post(new RegisterCommandsEvent(dispatcher, Commands.CommandSelection.DEDICATED, context));
    }

    @Override
    public void started(MinecraftServer server) {
        NeoForge.EVENT_BUS.post(new ServerStartedEvent(server));
    }

    @Override
    public void stopping(MinecraftServer server) {
        NeoForge.EVENT_BUS.post(new ServerStoppingEvent(server));
    }

    @Override
    public void stopped(MinecraftServer server) {
        NeoForge.EVENT_BUS.post(new ServerStoppedEvent(server));
    }

    @Override
    public void tickStart(MinecraftServer server) {
        NeoForge.EVENT_BUS.post(new ServerTickEvent.Pre(() -> true, server));
        for (ServerLevel level : server.getAllLevels()) {
            NeoForge.EVENT_BUS.post(new LevelTickEvent.Pre(() -> true, level));
        }
    }

    @Override
    public void tickEnd(MinecraftServer server) {
        for (ServerLevel level : server.getAllLevels()) {
            NeoForge.EVENT_BUS.post(new LevelTickEvent.Post(() -> true, level));
        }
        NeoForge.EVENT_BUS.post(new ServerTickEvent.Post(() -> true, server));
    }

    @Override
    public void levelLoad(MinecraftServer server, ServerLevel level) {
        NeoForge.EVENT_BUS.post(new LevelEvent.Load(level));
    }

    @Override
    public void playerJoin(ServerPlayer player) {
        NeoForge.EVENT_BUS.post(new PlayerEvent.PlayerLoggedInEvent(player));
    }

    @Override
    public void playerLeave(ServerPlayer player) {
        NeoForge.EVENT_BUS.post(new PlayerEvent.PlayerLoggedOutEvent(player));
    }

    @Override
    public void playerRespawn(ServerPlayer player, boolean fromEnd) {
        NeoForge.EVENT_BUS.post(new PlayerEvent.PlayerRespawnEvent(player, fromEnd));
    }

    @Override
    public void playerChangedDimension(ServerPlayer player, ServerLevel from) {
        NeoForge.EVENT_BUS.post(
            new PlayerEvent.PlayerChangedDimensionEvent(player, from.dimension(), player.level().dimension()));
    }

    @Override
    public boolean chat(ServerPlayer player, String message) {
        return !NeoForge.EVENT_BUS.post(new ServerChatEvent(player, message, Component.literal(message))).isCanceled();
    }

    @Override
    public boolean breakBlock(ServerPlayer player, ServerLevel level, BlockPos pos, BlockState state) {
        return !NeoForge.EVENT_BUS.post(new BreakBlockEvent(level, pos, state, player)).isCanceled();
    }

    @Override
    public boolean placeBlock(ServerPlayer player, ServerLevel level, BlockPos pos, BlockState state,
        BlockState against) {
        BlockSnapshot snapshot = BlockSnapshot.create(level.dimension(), level, pos);
        BlockEvent.EntityPlaceEvent event = new BlockEvent.EntityPlaceEvent(snapshot, against, player);
        placed(event, state);
        return !NeoForge.EVENT_BUS.post(event).isCanceled();
    }

    @Override
    public boolean useBlock(ServerPlayer player, InteractionHand hand, BlockHitResult hit) {
        return !NeoForge.EVENT_BUS
            .post(new PlayerInteractEvent.RightClickBlock(player, hand, hit.getBlockPos(), hit)).isCanceled();
    }

    @Override
    public boolean attackBlock(ServerPlayer player, BlockPos pos, Direction face) {
        return !NeoForge.EVENT_BUS.post(new PlayerInteractEvent.LeftClickBlock(player, pos, face,
            PlayerInteractEvent.LeftClickBlock.Action.START)).isCanceled();
    }

    @Override
    public boolean useItem(ServerPlayer player, InteractionHand hand) {
        return !NeoForge.EVENT_BUS.post(new PlayerInteractEvent.RightClickItem(player, hand)).isCanceled();
    }

    @Override
    public boolean useEntity(ServerPlayer player, InteractionHand hand, Entity target) {
        return !NeoForge.EVENT_BUS
            .post(new PlayerInteractEvent.EntityInteract(player, hand, target, target.position())).isCanceled();
    }

    @Override
    public boolean attackEntity(ServerPlayer player, Entity target) {
        return !NeoForge.EVENT_BUS.post(new AttackEntityEvent(player, target)).isCanceled();
    }

    @Override
    public boolean damage(LivingEntity victim, DamageSource source, float amount) {
        return !NeoForge.EVENT_BUS
            .post(new LivingIncomingDamageEvent(victim, new DamageContainer(source, amount))).isCanceled();
    }

    @Override
    public void death(LivingEntity victim, DamageSource source) {
        NeoForge.EVENT_BUS.post(new LivingDeathEvent(victim, source));
    }

    @Override
    public void entityJoin(Entity entity, ServerLevel level) {
        NeoForge.EVENT_BUS.post(new EntityJoinLevelEvent(entity, level));
    }

    /** The server has not written the block yet, so the event would read the old one from the world. */
    private static void placed(BlockEvent.EntityPlaceEvent event, BlockState state) {
        try {
            java.lang.reflect.Field field = BlockEvent.EntityPlaceEvent.class.getDeclaredField("placedBlock");
            field.setAccessible(true);
            field.set(event, state);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException(failure);
        }
    }

    /** The loader's lifecycle class hands mods the server; its own start would also run the loader's game patches. */
    private static void publish(MinecraftServer server) {
        try {
            java.lang.reflect.Field current = net.neoforged.neoforge.server.ServerLifecycleHooks.class.getDeclaredField("currentServer");
            current.setAccessible(true);
            current.set(null, server);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException(failure);
        }
    }
}
