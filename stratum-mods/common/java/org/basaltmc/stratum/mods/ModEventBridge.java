package org.basaltmc.stratum.mods;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.bukkit.Bukkit;
import org.bukkit.block.Block;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.plugin.Plugin;

/** Turns the server's Bukkit events into the {@link ServerHooks} calls, only while mods are loaded. */
public final class ModEventBridge {
    private static final Listener kListener = new Listener() {};
    private static Plugin owner;

    private ModEventBridge() {}

    private static ServerPlayer player(org.bukkit.entity.Player player) {
        return player instanceof CraftPlayer craft ? craft.getHandle() : null;
    }

    private static Entity entity(org.bukkit.entity.Entity entity) {
        return entity instanceof CraftEntity craft ? craft.getHandle() : null;
    }

    private static ServerLevel level(org.bukkit.World world) {
        return world instanceof CraftWorld craft ? craft.getHandle() : null;
    }

    private static BlockPos position(Block block) {
        return new BlockPos(block.getX(), block.getY(), block.getZ());
    }

    private static InteractionHand hand(EquipmentSlot slot) {
        return slot == EquipmentSlot.OFF_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
    }

    private static Direction face(org.bukkit.block.BlockFace face) {
        Direction direction = face == null ? null : Direction.byName(face.name().toLowerCase(java.util.Locale.ROOT));
        return direction == null ? Direction.UP : direction;
    }

    @SuppressWarnings("unchecked")
    private static <E extends Event> void on(Class<E> type, EventPriority priority, java.util.function.Consumer<E> action) {
        Bukkit.getPluginManager().registerEvent(type, kListener, priority, (listener, event) -> {
            if (type.isInstance(event)) {
                try {
                    action.accept((E) event);
                } catch (Throwable failure) {
                    ModLog.error("Mods could not be told about " + type.getSimpleName(), failure);
                }
            }
        }, owner, true);
    }

    private static <E extends Event & Cancellable> void veto(Class<E> type, java.util.function.Predicate<E> allowed) {
        on(type, EventPriority.LOW, event -> {
            if (!allowed.test(event)) {
                event.setCancelled(true);
            }
        });
    }

    private static Plugin internalPlugin() {
        var description = new org.bukkit.plugin.PluginDescriptionFile("Mods", "1", "org.basaltmc.stratum.mods.ModRuntime");
        var logger = java.util.logging.Logger.getLogger("Mods");
        return (Plugin) java.lang.reflect.Proxy.newProxyInstance(Plugin.class.getClassLoader(),
            new Class<?>[] {Plugin.class}, (proxy, method, arguments) -> switch (method.getName()) {
                case "isEnabled" -> true;
                case "getName" -> "Mods";
                case "getDescription", "getPluginMeta" -> description;
                case "getLogger" -> logger;
                case "namespace" -> "mods";
                case "hashCode" -> System.identityHashCode(proxy);
                case "equals" -> proxy == arguments[0];
                case "toString" -> "Mods";
                default -> null;
            });
    }

    public static void register(MinecraftServer server) {
        owner = internalPlugin();
        on(org.bukkit.event.player.PlayerJoinEvent.class, EventPriority.NORMAL,
            event -> ModRuntime.each(hook -> hook.playerJoin(player(event.getPlayer()))));
        on(org.bukkit.event.player.PlayerQuitEvent.class, EventPriority.NORMAL,
            event -> ModRuntime.each(hook -> hook.playerLeave(player(event.getPlayer()))));
        on(org.bukkit.event.player.PlayerRespawnEvent.class, EventPriority.MONITOR, event -> Bukkit.getScheduler()
            .runTask(owner, () -> ModRuntime.each(hook -> hook.playerRespawn(player(event.getPlayer()), false))));
        on(org.bukkit.event.player.PlayerChangedWorldEvent.class, EventPriority.NORMAL,
            event -> ModRuntime.each(
                hook -> hook.playerChangedDimension(player(event.getPlayer()), level(event.getFrom()))));
        veto(org.bukkit.event.player.AsyncPlayerChatEvent.class, event -> ModRuntime
            .allow(hook -> hook.chat(player(event.getPlayer()), event.getMessage())));
        veto(org.bukkit.event.block.BlockBreakEvent.class, event -> {
            ServerPlayer who = player(event.getPlayer());
            ServerLevel where = level(event.getBlock().getWorld());
            BlockPos pos = position(event.getBlock());
            var state = where.getBlockState(pos);
            return ModRuntime.allow(hook -> hook.breakBlock(who, where, pos, state));
        });
        on(org.bukkit.event.block.BlockBreakEvent.class, EventPriority.MONITOR, event -> {
            ServerPlayer who = player(event.getPlayer());
            ServerLevel where = level(event.getBlock().getWorld());
            BlockPos pos = position(event.getBlock());
            var state = where.getBlockState(pos);
            ModRuntime.each(hook -> hook.blockBroken(who, where, pos, state));
        });
        veto(org.bukkit.event.block.BlockPlaceEvent.class, event -> {
            ServerPlayer who = player(event.getPlayer());
            ServerLevel where = level(event.getBlock().getWorld());
            BlockPos pos = position(event.getBlock());
            // The server announces a placement before writing it, so the new state comes from the item.
            var item = event.getItemInHand().getType();
            var state = item.isBlock() ? BuiltInRegistries.BLOCK.getValue(Identifier.parse(item.getKey().toString()))
                .defaultBlockState() : where.getBlockState(pos);
            var against = where.getBlockState(position(event.getBlockAgainst()));
            return ModRuntime.allow(hook -> hook.placeBlock(who, where, pos, state, against));
        });
        on(org.bukkit.event.player.PlayerInteractEvent.class, EventPriority.LOW, event -> {
            ServerPlayer who = player(event.getPlayer());
            InteractionHand used = hand(event.getHand());
            Block block = event.getClickedBlock();
            boolean allowed = switch (event.getAction()) {
                case RIGHT_CLICK_BLOCK -> {
                    Direction side = face(event.getBlockFace());
                    BlockPos pos = position(block);
                    var hit = new BlockHitResult(Vec3.atCenterOf(pos), side, pos, false);
                    yield ModRuntime.allow(hook -> hook.useBlock(who, used, hit));
                }
                case LEFT_CLICK_BLOCK -> ModRuntime
                    .allow(hook -> hook.attackBlock(who, position(block), face(event.getBlockFace())));
                case RIGHT_CLICK_AIR -> ModRuntime.allow(hook -> hook.useItem(who, used));
                default -> true;
            };
            if (!allowed) {
                event.setCancelled(true);
            }
        });
        veto(org.bukkit.event.player.PlayerInteractEntityEvent.class, event -> {
            ServerPlayer who = player(event.getPlayer());
            Entity target = entity(event.getRightClicked());
            return target == null || ModRuntime.allow(hook -> hook.useEntity(who, hand(event.getHand()), target));
        });
        veto(io.papermc.paper.event.player.PrePlayerAttackEntityEvent.class, event -> {
            ServerPlayer who = player(event.getPlayer());
            Entity target = entity(event.getAttacked());
            return target == null || ModRuntime.allow(hook -> hook.attackEntity(who, target));
        });
        veto(org.bukkit.event.entity.EntityDamageEvent.class, event -> {
            if (!(entity(event.getEntity()) instanceof LivingEntity victim)) {
                return true;
            }
            DamageSource source = source(event);
            return ModRuntime.allow(hook -> hook.damage(victim, source, (float) event.getDamage()));
        });
        on(org.bukkit.event.entity.EntityDeathEvent.class, EventPriority.MONITOR, event -> {
            if (entity(event.getEntity()) instanceof LivingEntity victim) {
                var last = event.getEntity().getLastDamageCause();
                DamageSource source = last == null ? victim.damageSources().generic() : source(last);
                ModRuntime.each(hook -> hook.death(victim, source));
            }
        });
        on(org.bukkit.event.entity.EntitySpawnEvent.class, EventPriority.MONITOR, event -> {
            Entity spawned = entity(event.getEntity());
            ServerLevel where = level(event.getEntity().getWorld());
            if (spawned != null && where != null) {
                ModRuntime.each(hook -> hook.entityJoin(spawned, where));
            }
        });
        on(org.bukkit.event.world.WorldLoadEvent.class, EventPriority.NORMAL,
            event -> ModRuntime.each(hook -> hook.levelLoad(server, level(event.getWorld()))));
    }

    private static DamageSource source(org.bukkit.event.entity.EntityDamageEvent event) {
        var victim = (LivingEntity) entity(event.getEntity());
        var sources = victim.damageSources();
        if (event instanceof org.bukkit.event.entity.EntityDamageByEntityEvent hit) {
            Entity attacker = entity(hit.getDamager());
            if (attacker instanceof ServerPlayer player) {
                return sources.playerAttack(player);
            }
            if (attacker instanceof LivingEntity mob) {
                return sources.mobAttack(mob);
            }
        }
        return sources.generic();
    }

    /** Called once the server's worlds exist: commands first, as vanilla builds them before the server starts. */
    public static void starting(MinecraftServer server) {
        register(server);
        ModRuntime.each(hook -> hook.starting(server));
        var context = net.minecraft.commands.Commands.createValidationContext(server.registryAccess());
        ModRuntime.each(hook -> hook.registerCommands(server.getCommands().getDispatcher(), context));
        for (ServerLevel level : server.getAllLevels()) {
            ModRuntime.each(hook -> hook.levelLoad(server, level));
        }
    }

    public static void started(MinecraftServer server) {
        ModRuntime.each(hook -> hook.started(server));
    }

    public static void stopping(MinecraftServer server) {
        ModRuntime.each(hook -> hook.stopping(server));
    }

    public static void stopped(MinecraftServer server) {
        ModRuntime.each(hook -> hook.stopped(server));
    }

    public static void tickStart(MinecraftServer server) {
        ModRuntime.each(hook -> hook.tickStart(server));
    }

    public static void tickEnd(MinecraftServer server) {
        ModRuntime.each(hook -> hook.tickEnd(server));
    }
}
