package moth.trickroom.ability;

import moth.trickroom.TrickRoomMod;
import moth.trickroom.compat.SpiritumCompat;
import moth.trickroom.entity.TrickRoomEntity;
import moth.trickroom.util.ModAdvancements;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleFadeS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleS2CPacket;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public final class Crunch {
    private static final int SHRINK_FACTOR = 5;
    private static final int COUNTDOWN_TICKS = 5 * 20;
    public static final int SHRUNK_TICKS = 30 * 20;
    public static final int COOLDOWN_TICKS = 60 * 20;
    private static final int MAX_FLIGHT_TICKS = 3 * 20;
    private static final double MAX_FLIGHT_SPEED = 1.6D;
    private static final float DAMAGE = 12.0F;
    private static final RegistryKey<DamageType> DAMAGE_TYPE =
            RegistryKey.of(RegistryKeys.DAMAGE_TYPE, TrickRoomMod.id("crunch"));

    private static final List<Pending> PENDING = new ArrayList<>();

    private Crunch() {
    }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(Crunch::tick);
        ServerLifecycleEvents.SERVER_STARTED.register(server -> PENDING.clear());
    }

    public static boolean cast(ServerWorld world, PlayerEntity user, TrickRoomEntity room) {
        if (!(user instanceof ServerPlayerEntity caster) || !room.hasRoomBounds() || room.isCrunched()) {
            return false;
        }
        Box old = room.getRoomBounds();

        List<ServerPlayerEntity> targets = new ArrayList<>();
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (player != user && player.isAlive() && !player.isCreative() && !player.isSpectator() && room.contains(player)) {
                targets.add(player);
            }
        }

        double centerX = (old.minX + old.maxX) / 2.0D;
        double centerZ = (old.minZ + old.maxZ) / 2.0D;
        double halfWidth = old.getLengthX() / SHRINK_FACTOR / 2.0D;
        double height = old.getLengthY() / SHRINK_FACTOR;
        room.startCrunch(old, world.getTime() + SHRUNK_TICKS);
        room.setRoomBounds(new Box(
                centerX - halfWidth, old.minY, centerZ - halfWidth,
                centerX + halfWidth, old.minY + height, centerZ + halfWidth));

        world.playSound(null, room.getBlockPos(), SoundEvents.BLOCK_RESPAWN_ANCHOR_DEPLETE.value(), SoundCategory.PLAYERS, 7.0F, 0.5F);
        PENDING.add(new Pending(world, room, caster, new Vec3d(centerX + 0.5D, old.minY + 1.0D, centerZ + 0.5D), targets));
        return true;
    }

    private static void tick(MinecraftServer server) {
        Iterator<Pending> iterator = PENDING.iterator();
        while (iterator.hasNext()) {
            Pending crunch = iterator.next();
            if (crunch.room.isRemoved() || crunch.room.isFadingOut()) {
                iterator.remove();
                continue;
            }
            crunch.age++;
            if (crunch.flying) {
                propel(crunch);
            }

            int ticksLeft = COUNTDOWN_TICKS - crunch.age;
            if (ticksLeft > 0 && (ticksLeft % 20 == 0 || crunch.age == 1)) {
                Text warning = Text.literal("CRUNCH " + (ticksLeft + 19) / 20)
                        .formatted(Formatting.RED, Formatting.BOLD);
                List<ServerPlayerEntity> viewers = new ArrayList<>(crunch.targets);
                viewers.add(crunch.caster);
                for (ServerPlayerEntity player : viewers) {
                    player.networkHandler.sendPacket(new TitleFadeS2CPacket(0, 25, 5));
                    player.networkHandler.sendPacket(new TitleS2CPacket(warning));
                }
            }
            if (crunch.age == COUNTDOWN_TICKS) {
                punish(crunch);
            }
            if (crunch.age >= SHRUNK_TICKS) {
                crunch.room.restoreCrunch();
                crunch.world.playSound(null, crunch.room.getBlockPos(), SoundEvents.BLOCK_RESPAWN_ANCHOR_CHARGE, SoundCategory.PLAYERS, 7.0F, 0.5F);
                iterator.remove();
            }
        }
    }

    private static void propel(Pending crunch) {
        ServerPlayerEntity caster = crunch.caster;
        if (caster.isRemoved() || !caster.isAlive() || caster.getEntityWorld() != crunch.world) {
            crunch.flying = false;
            return;
        }
        double x = crunch.destination.x - caster.getX();
        double z = crunch.destination.z - caster.getZ();
        double distance = Math.sqrt(x * x + z * z);
        boolean arrived = distance < 1.5D || crunch.age >= MAX_FLIGHT_TICKS;

        Vec3d velocity = Vec3d.ZERO;
        if (!arrived) {
            double height = crunch.destination.y + (distance > 6.0D ? 4.0D : 0.0D);
            double speed = Math.min(MAX_FLIGHT_SPEED, distance * 0.35D);
            double y = Math.max(-0.8D, Math.min(0.8D, (height - caster.getY()) * 0.25D));
            velocity = new Vec3d(x / distance * speed, y, z / distance * speed);
        }
        caster.setVelocity(velocity);
        caster.networkHandler.sendPacket(new EntityVelocityUpdateS2CPacket(caster));
        caster.fallDistance = 0;
        crunch.flying = !arrived;
    }

    private static void punish(Pending crunch) {
        DamageSource source = new DamageSource(
                crunch.world.getRegistryManager().getOrThrow(RegistryKeys.DAMAGE_TYPE).getOrThrow(DAMAGE_TYPE));
        for (ServerPlayerEntity player : crunch.targets) {
            if (player.isRemoved() || !player.isAlive() || player.getEntityWorld() != crunch.world
                    || crunch.room.insideBarrier(player)) {
                continue;
            }
            player.requestTeleport(crunch.destination.x, crunch.destination.y, crunch.destination.z);
            player.damage(crunch.world, source, DAMAGE);
            if (!player.isAlive()) {
                SpiritumCompat.onCrunchDeath(crunch.room, player);
            } else if (player.getHealth() < 6.0F) {
                ModAdvancements.grant(player, "borrowed_time");
            }
        }
    }

    private static final class Pending {
        private final ServerWorld world;
        private final TrickRoomEntity room;
        private final ServerPlayerEntity caster;
        private final Vec3d destination;
        private final List<ServerPlayerEntity> targets;
        private boolean flying = true;
        private int age;

        private Pending(ServerWorld world, TrickRoomEntity room, ServerPlayerEntity caster,
                        Vec3d destination, List<ServerPlayerEntity> targets) {
            this.world = world;
            this.room = room;
            this.caster = caster;
            this.destination = destination;
            this.targets = targets;
        }
    }
}