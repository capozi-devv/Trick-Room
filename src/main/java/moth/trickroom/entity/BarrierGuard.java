package moth.trickroom.entity;

import moth.trickroom.TrickRoomMod;
import moth.trickroom.util.Immunity;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class BarrierGuard {
    private static final double TELEPORT_DISTANCE_SQUARED = 64.0D;

    private static final Map<UUID, Vec3d> LAST_INSIDE = new HashMap<>();

    private BarrierGuard() {
    }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(BarrierGuard::tick);
        ServerLifecycleEvents.SERVER_STARTED.register(server -> LAST_INSIDE.clear());
    }

    private static void tick(MinecraftServer server) {
        if (TrickRoomMod.trickRoomEntities.isEmpty()) {
            LAST_INSIDE.clear();
            return;
        }
        Set<UUID> tracked = new HashSet<>();
        for (TrickRoomEntity room : new ArrayList<>(TrickRoomMod.trickRoomEntities)) {
            if (room.isRemoved() || room.isFadingOut() || !room.hasRoomBounds()
                    || !(room.getEntityWorld() instanceof ServerWorld world)) {
                continue;
            }
            Box bounds = room.getEffectBounds();
            for (ServerPlayerEntity player : world.getPlayers()) {
                if (!player.isAlive() || player.isCreative() || player.isSpectator() || player.hasVehicle() || Immunity.isImmune(player)) {
                    continue;
                }
                Vec3d position = new Vec3d(player.getX(), player.getY(), player.getZ());
                Vec3d last = LAST_INSIDE.get(player.getUuid());
                if (bounds.contains(position)) {
                    LAST_INSIDE.put(player.getUuid(), position);
                    tracked.add(player.getUuid());
                } else if (last != null && bounds.contains(last) && last.squaredDistanceTo(position) < TELEPORT_DISTANCE_SQUARED) {
                    player.requestTeleport(last.x, last.y, last.z);
                    player.setVelocity(Vec3d.ZERO);
                    player.networkHandler.sendPacket(new EntityVelocityUpdateS2CPacket(player));
                    tracked.add(player.getUuid());
                }
            }
        }
        LAST_INSIDE.keySet().retainAll(tracked);
    }
}
