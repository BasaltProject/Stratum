package org.basaltmc.stratum.mods.forge;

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
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.common.util.Result;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.config.ConfigTracker;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.loading.FMLPaths;
import org.basaltmc.stratum.mods.ServerHooks;

/** Raises Forge's own events, each on its own bus. */
final class ForgeHooks implements ServerHooks {
    @Override
    public void starting(MinecraftServer server) {
        publish(server);
        ConfigTracker.loadConfigs(ModConfig.Type.SERVER, FMLPaths.CONFIGDIR.get());
        ServerAboutToStartEvent.BUS.post(new ServerAboutToStartEvent(server));
        ServerStartingEvent.BUS.post(new ServerStartingEvent(server));
    }

    @Override
    public void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context) {
        RegisterCommandsEvent.BUS.post(new RegisterCommandsEvent(dispatcher, Commands.CommandSelection.DEDICATED, context));
    }

    @Override
    public void started(MinecraftServer server) {
        ServerStartedEvent.BUS.post(new ServerStartedEvent(server));
    }

    @Override
    public void stopping(MinecraftServer server) {
        ServerStoppingEvent.BUS.post(new ServerStoppingEvent(server));
    }

    @Override
    public void stopped(MinecraftServer server) {
        ServerStoppedEvent.BUS.post(new ServerStoppedEvent(server));
    }

    @Override
    public void tickStart(MinecraftServer server) {
        TickEvent.ServerTickEvent.Pre.BUS.post(new TickEvent.ServerTickEvent.Pre(() -> true, server));
        for (ServerLevel level : server.getAllLevels()) {
            TickEvent.LevelTickEvent.Pre.BUS.post(new TickEvent.LevelTickEvent.Pre(LogicalSide.SERVER, level, () -> true));
        }
    }

    @Override
    public void tickEnd(MinecraftServer server) {
        for (ServerLevel level : server.getAllLevels()) {
            TickEvent.LevelTickEvent.Post.BUS.post(new TickEvent.LevelTickEvent.Post(LogicalSide.SERVER, level, () -> true));
        }
        TickEvent.ServerTickEvent.Post.BUS.post(new TickEvent.ServerTickEvent.Post(() -> true, server));
    }

    @Override
    public void levelLoad(MinecraftServer server, ServerLevel level) {
        LevelEvent.Load.BUS.post(new LevelEvent.Load(level));
    }

    @Override
    public void playerJoin(ServerPlayer player) {
        PlayerEvent.PlayerLoggedInEvent.BUS.post(new PlayerEvent.PlayerLoggedInEvent(player));
    }

    @Override
    public void playerLeave(ServerPlayer player) {
        PlayerEvent.PlayerLoggedOutEvent.BUS.post(new PlayerEvent.PlayerLoggedOutEvent(player));
    }

    @Override
    public void playerRespawn(ServerPlayer player, boolean fromEnd) {
        PlayerEvent.PlayerRespawnEvent.BUS.post(new PlayerEvent.PlayerRespawnEvent(player, fromEnd));
    }

    @Override
    public void playerChangedDimension(ServerPlayer player, ServerLevel from) {
        PlayerEvent.PlayerChangedDimensionEvent.BUS.post(new PlayerEvent.PlayerChangedDimensionEvent(player, from.dimension(), player.level().dimension()));
    }

    @Override
    public boolean chat(ServerPlayer player, String message) {
        return !ServerChatEvent.BUS.post(new ServerChatEvent(player, message, Component.literal(message)));
    }

    @Override
    public boolean breakBlock(ServerPlayer player, ServerLevel level, BlockPos pos, BlockState state) {
        return !BlockEvent.BreakEvent.BUS.post(new BlockEvent.BreakEvent(level, pos, state, player, Result.DEFAULT));
    }

    @Override
    public boolean placeBlock(ServerPlayer player, ServerLevel level, BlockPos pos, BlockState state,
        BlockState against) {
        BlockSnapshot snapshot = BlockSnapshot.create(level.dimension(), level, pos);
        BlockEvent.EntityPlaceEvent event = new BlockEvent.EntityPlaceEvent(snapshot, against, player);
        placed(event, state);
        return !BlockEvent.EntityPlaceEvent.BUS.post(event);
    }

    @Override
    public boolean useBlock(ServerPlayer player, InteractionHand hand, BlockHitResult hit) {
        return !PlayerInteractEvent.RightClickBlock.BUS.post(new PlayerInteractEvent.RightClickBlock(player, hand, hit.getBlockPos(), hit));
    }

    @Override
    public boolean attackBlock(ServerPlayer player, BlockPos pos, Direction face) {
        return !PlayerInteractEvent.LeftClickBlock.BUS.post(new PlayerInteractEvent.LeftClickBlock(player, pos, face,
            PlayerInteractEvent.LeftClickBlock.Action.START));
    }

    @Override
    public boolean useItem(ServerPlayer player, InteractionHand hand) {
        return !PlayerInteractEvent.RightClickItem.BUS.post(new PlayerInteractEvent.RightClickItem(player, hand));
    }

    @Override
    public boolean useEntity(ServerPlayer player, InteractionHand hand, Entity target) {
        return !PlayerInteractEvent.EntityInteractSpecific.BUS
            .post(new PlayerInteractEvent.EntityInteractSpecific(player, hand, target, target.position()));
    }

    @Override
    public boolean attackEntity(ServerPlayer player, Entity target) {
        return !AttackEntityEvent.BUS.post(new AttackEntityEvent(player, target));
    }

    @Override
    public boolean damage(LivingEntity victim, DamageSource source, float amount) {
        return !LivingAttackEvent.BUS.post(new LivingAttackEvent(victim, source, amount));
    }

    @Override
    public void death(LivingEntity victim, DamageSource source) {
        LivingDeathEvent.BUS.post(new LivingDeathEvent(victim, source));
    }

    @Override
    public void entityJoin(Entity entity, ServerLevel level) {
        EntityJoinLevelEvent.BUS.post(new EntityJoinLevelEvent(entity, level));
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
            java.lang.reflect.Field current = net.minecraftforge.server.ServerLifecycleHooks.class.getDeclaredField("currentServer");
            current.setAccessible(true);
            current.set(null, server);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException(failure);
        }
    }
}
