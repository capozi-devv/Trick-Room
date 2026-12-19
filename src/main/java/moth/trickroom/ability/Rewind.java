package moth.trickroom.ability;

import moth.trickroom.TrickRoomMod;
import moth.trickroom.entity.ModEntityTypes;
import moth.trickroom.entity.RewindRodEntity;
import moth.trickroom.entity.TrickRoomEntity;
import moth.trickroom.item.ModItems;
import moth.trickroom.item.TrickRoomItem;
import moth.trickroom.util.ModAdvancements;
import moth.trickroom.util.TrickRoomNbt;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class Rewind {
    public static final int COOLDOWN_TICKS = 60 * 20;
    private static final int INTERVAL_TICKS = 20;
    private static final int PREVIEW_INTERVAL_TICKS = 4;
    private static final int SECONDS_BACK = 5;
    private static final int MAX_PREVIEWS = 16;
    private static final DustParticleEffect REDSTONE = new DustParticleEffect(0xFF1A1A, 1.0F);

    private static final Map<UUID, ArrayDeque<Snapshot>> HISTORY = new HashMap<>();
    private static final Map<UUID, UUID> RODS = new HashMap<>();

    private record Snapshot(RegistryKey<World> dimension, double x, double y, double z, float health) {
    }

    private record Wanted(ServerWorld world, double x, double y, double z) {
    }

    private Rewind() {
    }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(Rewind::tick);
        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            HISTORY.clear();
            RODS.clear();
        });
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            for (UUID rodId : RODS.values()) {
                discardRod(server, rodId);
            }
            RODS.clear();
        });
    }

    private static void tick(MinecraftServer server) {
        if (server.getTicks() % PREVIEW_INTERVAL_TICKS == 0) {
            showPreviews(server);
        }
        if (server.getTicks() % INTERVAL_TICKS != 0) {
            return;
        }
        Set<UUID> seen = new HashSet<>();
        for (TrickRoomEntity room : new ArrayList<>(TrickRoomMod.trickRoomEntities)) {
            if (!room.isExalted() || room.isRemoved() || room.isFadingOut()
                    || !(room.getEntityWorld() instanceof ServerWorld world)) {
                continue;
            }
            for (ServerPlayerEntity player : world.getPlayers()) {
                if (!player.isAlive() || player.isSpectator() || !room.contains(player) || !seen.add(player.getUuid())) {
                    continue;
                }
                ArrayDeque<Snapshot> history = HISTORY.computeIfAbsent(player.getUuid(), id -> new ArrayDeque<>());
                history.addLast(new Snapshot(world.getRegistryKey(), player.getX(), player.getY(), player.getZ(), player.getHealth()));
                while (history.size() > SECONDS_BACK + 1) {
                    history.pollFirst();
                }
            }
        }
        HISTORY.keySet().retainAll(seen);
    }

    private static void showPreviews(MinecraftServer server) {
        Map<UUID, Wanted> wanted = new HashMap<>();
        for (ServerPlayerEntity holder : server.getPlayerManager().getPlayerList()) {
            if (!holder.isAlive() || !isRewindReady(holder)) {
                continue;
            }
            ServerWorld world = holder.getEntityWorld();
            TrickRoomEntity room = null;
            for (TrickRoomEntity candidate : new ArrayList<>(TrickRoomMod.trickRoomEntities)) {
                if (candidate.isExalted() && !candidate.isRemoved() && !candidate.isFadingOut()
                        && candidate.getEntityWorld() == world && candidate.getEffectBounds().intersects(holder.getBoundingBox())) {
                    room = candidate;
                    break;
                }
            }
            if (room == null) {
                continue;
            }
            int shown = 0;
            for (ServerPlayerEntity target : world.getPlayers()) {
                if (shown >= MAX_PREVIEWS) {
                    break;
                }
                if (!target.isAlive() || target.isSpectator() || !room.contains(target)) {
                    continue;
                }
                ArrayDeque<Snapshot> history = HISTORY.get(target.getUuid());
                if (history == null || history.size() < 2) {
                    continue;
                }
                Snapshot snapshot = history.peekFirst();
                if (!snapshot.dimension().equals(world.getRegistryKey())) {
                    continue;
                }
                if (wanted.putIfAbsent(target.getUuid(), new Wanted(world, snapshot.x(), snapshot.y(), snapshot.z())) == null) {
                    shown++;
                }
            }
        }
        syncRods(server, wanted);
    }

    private static void syncRods(MinecraftServer server, Map<UUID, Wanted> wanted) {
        Iterator<Map.Entry<UUID, UUID>> iterator = RODS.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, UUID> entry = iterator.next();
            if (!wanted.containsKey(entry.getKey())) {
                discardRod(server, entry.getValue());
                iterator.remove();
            }
        }
        for (Map.Entry<UUID, Wanted> entry : wanted.entrySet()) {
            Wanted spot = entry.getValue();
            UUID rodId = RODS.get(entry.getKey());
            Entity rod = rodId == null ? null : findRod(server, rodId);
            if (rod != null && rod.getEntityWorld() == spot.world()) {
                if (rod.squaredDistanceTo(spot.x(), spot.y(), spot.z()) > 0.01D) {
                    rod.setPosition(spot.x(), spot.y(), spot.z());
                }
                continue;
            }
            if (rod != null) {
                rod.discard();
            }
            RewindRodEntity fresh = new RewindRodEntity(ModEntityTypes.REWIND_ROD, spot.world());
            fresh.setPosition(spot.x(), spot.y(), spot.z());
            if (spot.world().spawnEntity(fresh)) {
                RODS.put(entry.getKey(), fresh.getUuid());
            }
        }
    }

    private static Entity findRod(MinecraftServer server, UUID rodId) {
        for (ServerWorld world : server.getWorlds()) {
            Entity entity = world.getEntity(rodId);
            if (entity != null) {
                return entity;
            }
        }
        return null;
    }

    private static void discardRod(MinecraftServer server, UUID rodId) {
        Entity rod = findRod(server, rodId);
        if (rod != null) {
            rod.discard();
        }
    }

    private static boolean isRewindReady(ServerPlayerEntity player) {
        ItemStack stack = player.getMainHandStack();
        if (!stack.isOf(ModItems.EXALTED_TRICK_ROOM) || player.getItemCooldownManager().isCoolingDown(stack)) {
            return false;
        }
        NbtCompound nbt = TrickRoomNbt.get(stack);
        return nbt == null || nbt.getInt(TrickRoomItem.ABILITY_MODE_KEY, 0) == 0;
    }

    public static boolean cast(ServerWorld world, PlayerEntity user, TrickRoomEntity room) {
        if (!room.hasRoomBounds()) {
            return false;
        }
        boolean rewound = false;
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (!player.isAlive() || player.isSpectator() || !room.contains(player)) {
                continue;
            }
            ArrayDeque<Snapshot> history = HISTORY.get(player.getUuid());
            if (history == null || history.size() < 2) {
                continue;
            }
            Snapshot snapshot = history.peekFirst();
            if (!snapshot.dimension().equals(world.getRegistryKey())) {
                continue;
            }
            float healthBefore = player.getHealth();
            world.spawnParticles(REDSTONE, player.getX(), player.getY() + 1.0D, player.getZ(), 40, 0.4D, 0.8D, 0.4D, 0.0D);
            player.requestTeleport(snapshot.x(), snapshot.y(), snapshot.z());
            player.setHealth(Math.min(snapshot.health(), player.getMaxHealth()));
            if (user instanceof ServerPlayerEntity caster && healthBefore <= 6.0F && snapshot.health() - healthBefore >= 8.0F) {
                ModAdvancements.grant(caster, "back_from_the_brink");
            }
            player.fallDistance = 0;
            player.setVelocity(Vec3d.ZERO);
            player.networkHandler.sendPacket(new EntityVelocityUpdateS2CPacket(player));
            world.spawnParticles(REDSTONE, snapshot.x(), snapshot.y() + 1.0D, snapshot.z(), 40, 0.4D, 0.8D, 0.4D, 0.0D);
            world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 1.0F, 0.6F);
            history.clear();
            rewound = true;
        }
        if (rewound) {
            world.playSound(null, room.getBlockPos(), SoundEvents.BLOCK_RESPAWN_ANCHOR_CHARGE, SoundCategory.PLAYERS, 7.0F, 1.6F);
        }
        return rewound;
    }
}
