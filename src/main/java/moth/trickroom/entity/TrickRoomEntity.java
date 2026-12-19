package moth.trickroom.entity;

import moth.trickroom.TrickRoomMod;
import moth.trickroom.effect.ModStatusEffects;
import moth.trickroom.network.TrickRoomFlashPacket;
import moth.trickroom.compat.SpiritumCompat;
import moth.trickroom.util.RoomPersistence;
<<<<<<< Updated upstream
=======
import moth.trickroom.util.Immunity;
>>>>>>> Stashed changes
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.Fluid;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;

import java.util.*;

public class TrickRoomEntity extends Entity {
    public static final int FADE_OUT_TICKS = 30;

    private static final String MIN_X_KEY = "MinX";
    private static final String MIN_Y_KEY = "MinY";
    private static final String MIN_Z_KEY = "MinZ";
    private static final String MAX_X_KEY = "MaxX";
    private static final String MAX_Y_KEY = "MaxY";
    private static final String MAX_Z_KEY = "MaxZ";
    private static final String FADE_TICKS_KEY = "FadeTicks";
    private static final String EXALTED_KEY = "Exalted";

    public List<String> unaffected = List.of();

    private static final TrackedData<Integer> MIN_X = DataTracker.registerData(TrickRoomEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Integer> MIN_Y = DataTracker.registerData(TrickRoomEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Integer> MIN_Z = DataTracker.registerData(TrickRoomEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Integer> MAX_X = DataTracker.registerData(TrickRoomEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Integer> MAX_Y = DataTracker.registerData(TrickRoomEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Integer> MAX_Z = DataTracker.registerData(TrickRoomEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Integer> FADE_TICKS = DataTracker.registerData(TrickRoomEntity.class, TrackedDataHandlerRegistry.INTEGER);

<<<<<<< Updated upstream
<<<<<<< Updated upstream
<<<<<<< Updated upstream
<<<<<<< Updated upstream
    private static final TrackedData<Boolean> EXALTED = DataTracker.registerData(TrickRoomEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
=======
    public static final TrackedData<Boolean> EXALTED = DataTracker.registerData(TrickRoomEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
>>>>>>> Stashed changes

=======
    public static final TrackedData<Boolean> EXALTED = DataTracker.registerData(TrickRoomEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

    public final Set<UUID> spiritOwners = new HashSet<>();
>>>>>>> Stashed changes
=======
    public static final TrackedData<Boolean> EXALTED = DataTracker.registerData(TrickRoomEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

    public final Set<UUID> spiritOwners = new HashSet<>();
>>>>>>> Stashed changes
=======
    public static final TrackedData<Boolean> EXALTED = DataTracker.registerData(TrickRoomEntity.class, TrackedDataHandlerRegistry.BOOLEAN);


    public final Set<UUID> spiritOwners = new HashSet<>();

>>>>>>> Stashed changes
    private final Set<UUID> reversedEntities = new HashSet<>();
    private long openedAt = -1L;
    private Box crunchOriginal;
    private long crunchEnd;

    public TrickRoomEntity(EntityType<? extends TrickRoomEntity> type, World world) {
        super(type, world);
        this.noClip = true;
        this.setNoGravity(true);
    }

    public static TrickRoomEntity create(World world, BlockPos footBlock) {
        TrickRoomEntity room = new TrickRoomEntity(ModEntityTypes.TRICK_ROOM, world);
        room.setRoomBounds(TrickRoomCollision.boundsCenteredAtFeet(footBlock));
        return room;
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        builder.add(MIN_X, 0);
        builder.add(MIN_Y, 0);
        builder.add(MIN_Z, 0);
        builder.add(MAX_X, 0);
        builder.add(MAX_Y, 0);
        builder.add(MAX_Z, 0);
        builder.add(FADE_TICKS, 0);
        builder.add(EXALTED, false);
    }
    @Override
    public void tick() {
        super.tick();
        if (!TrickRoomMod.trickRoomEntities.contains(this)) TrickRoomMod.trickRoomEntities.add(this);
        this.setVelocity(Vec3d.ZERO);
        tickFadeOut();
        if (hasRoomBounds()) {
            refreshRoomBoundingBox();
        }
        if (this.getEntityWorld() instanceof ServerWorld serverWorld) {
            reverseEffectsForNewEntrants(serverWorld);
            if (isExalted()) {
<<<<<<< Updated upstream
                SpiritumCompat.tick(this, serverWorld);
=======
>>>>>>> Stashed changes
            }
            if (openedAt < 0L) {
                openedAt = serverWorld.getTime();
            }
            if (isExalted() && serverWorld.getTime() - openedAt >= 12000L) {
                beginFadeOut();
            }
            if (crunchOriginal != null && serverWorld.getTime() >= crunchEnd) {
                restoreCrunch();
            }
<<<<<<< Updated upstream
<<<<<<< Updated upstream
        }
        if (dataTracker.get(EXALTED)) {

            if (this.age >= 12000) {
                beginFadeOut();
            }
=======
>>>>>>> Stashed changes
=======
>>>>>>> Stashed changes
        }
    }

    @Override
    protected boolean updateWaterState() {
        return false; // this check HELLA lags the game, likely since the AB is so big and round oughhh
    }

    @Override
    public boolean updateMovementInFluid(TagKey<Fluid> tag, double speed) {
        return false; // ditto
    }

    @Override
    public void remove(RemovalReason reason) {
        TrickRoomMod.trickRoomEntities.remove(this);
        SpiritumCompat.onRoomRemoved(this);
        super.remove(reason);
    }

    public boolean isExalted() {
        return this.dataTracker.get(EXALTED);
    }

<<<<<<< Updated upstream
<<<<<<< Updated upstream
<<<<<<< Updated upstream
=======
=======
>>>>>>> Stashed changes
=======
>>>>>>> Stashed changes
    public boolean isCrunched() {
        return crunchOriginal != null;
    }

    public void startCrunch(Box original, long endTime) {
        crunchOriginal = original;
        crunchEnd = endTime;
    }

    public void restoreCrunch() {
        if (crunchOriginal != null) {
            Box original = crunchOriginal;
            crunchOriginal = null;
            setRoomBounds(original);
        }
    }

<<<<<<< Updated upstream
<<<<<<< Updated upstream
>>>>>>> Stashed changes
=======
>>>>>>> Stashed changes
=======
>>>>>>> Stashed changes
    public void setExalted(boolean exalted) {
        this.dataTracker.set(EXALTED, exalted);
    }

    public void setRoomBounds(Box bounds) {
        setRoomBounds(
                MathHelper.floor(bounds.minX),
                MathHelper.floor(bounds.minY),
                MathHelper.floor(bounds.minZ),
                MathHelper.ceil(bounds.maxX),
                MathHelper.ceil(bounds.maxY),
                MathHelper.ceil(bounds.maxZ)
        );
    }

    public Box getRoomBounds() {
        return new Box(
                this.dataTracker.get(MIN_X),
                this.dataTracker.get(MIN_Y),
                this.dataTracker.get(MIN_Z),
                this.dataTracker.get(MAX_X),
                this.dataTracker.get(MAX_Y),
                this.dataTracker.get(MAX_Z)
        );
    }

    public boolean hasRoomBounds() {
        return this.dataTracker.get(MAX_X) > this.dataTracker.get(MIN_X)
                && this.dataTracker.get(MAX_Y) > this.dataTracker.get(MIN_Y)
                && this.dataTracker.get(MAX_Z) > this.dataTracker.get(MIN_Z);
    }

    public void beginFadeOut() {
        if (!isFadingOut()) {
            this.dataTracker.set(FADE_TICKS, FADE_OUT_TICKS);
            this.getEntityWorld().playSound(null, this.getBlockPos(), SoundEvents.BLOCK_RESPAWN_ANCHOR_DEPLETE.value(), SoundCategory.PLAYERS, 7.0F, 1.0F);
        }
    }

    public boolean isFadingOut() {
        return this.dataTracker.get(FADE_TICKS) > 0;
    }

    public float getFadeAlpha(float tickDelta) {
        int fadeTicks = this.dataTracker.get(FADE_TICKS);
        if (fadeTicks <= 0) {
            return 1.0F;
        }
        return MathHelper.clamp((fadeTicks - tickDelta) / (float) FADE_OUT_TICKS, 0.0F, 1.0F);
    }

     public Box getEffectBounds() {
        return crunchOriginal != null ? crunchOriginal : getRoomBounds();
    }

    public boolean contains(Entity entity) {
<<<<<<< Updated upstream
        return hasRoomBounds() && getEffectBounds().intersects(entity.getBoundingBox());
    }

    public boolean insideBarrier(Entity entity) {
        return hasRoomBounds() && getRoomBounds().intersects(entity.getBoundingBox());
=======
        return hasRoomBounds() && getEffectBounds().intersects(entity.getBoundingBox()) && !Immunity.isImmune(entity);
    }

    public boolean insideBarrier(Entity entity) {
        return hasRoomBounds() && getRoomBounds().intersects(entity.getBoundingBox()) && !Immunity.isImmune(entity);
    }

    public int ticksLeft(long now) {
        return openedAt < 0 ? 12000 : (int) Math.max(0, 12000 - (now - openedAt));
>>>>>>> Stashed changes
    }

    public int ticksLeft(long now) {
        return openedAt < 0 ? 12000 : (int) Math.max(0, 12000 - (now - openedAt));
    }

    @Override
    public void onTrackedDataSet(TrackedData<?> data) {
        super.onTrackedDataSet(data);
        if ((data == MIN_X || data == MIN_Y || data == MIN_Z || data == MAX_X || data == MAX_Y || data == MAX_Z)
                && hasRoomBounds()) {
            refreshRoomBoundingBox();
        }
    }

    @Override
    public boolean shouldRender(double distance) {
        return true;
    }

    @Override
    public boolean shouldRender(double cameraX, double cameraY, double cameraZ) {
        return true;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean canHit() {
        return false;
    }

    @Override
    public boolean damage(ServerWorld world, DamageSource source, float amount) {
        return false;
    }

    @Override
    protected void readCustomData(ReadView view) {
        if (view.getOptionalInt(MIN_X_KEY).isPresent()
                && view.getOptionalInt(MIN_Y_KEY).isPresent()
                && view.getOptionalInt(MIN_Z_KEY).isPresent()
                && view.getOptionalInt(MAX_X_KEY).isPresent()
                && view.getOptionalInt(MAX_Y_KEY).isPresent()
                && view.getOptionalInt(MAX_Z_KEY).isPresent()) {
            setRoomBounds(
                    view.getInt(MIN_X_KEY, 0),
                    view.getInt(MIN_Y_KEY, 0),
                    view.getInt(MIN_Z_KEY, 0),
                    view.getInt(MAX_X_KEY, 0),
                    view.getInt(MAX_Y_KEY, 0),
                    view.getInt(MAX_Z_KEY, 0)
            );
        }
        this.dataTracker.set(FADE_TICKS, view.getInt(FADE_TICKS_KEY, this.dataTracker.get(FADE_TICKS)));
        setExalted(view.getBoolean(EXALTED_KEY, false));
<<<<<<< Updated upstream
<<<<<<< Updated upstream
<<<<<<< Updated upstream
=======
=======
>>>>>>> Stashed changes
=======
>>>>>>> Stashed changes
        openedAt = view.getLong("OpenedAt", -1L);
        crunchEnd = view.getLong("CrunchEnd", 0L);
        crunchOriginal = RoomPersistence.boxFromString(view.getString("CrunchOriginal", ""));
        RoomPersistence.uuidsFromString(reversedEntities, view.getString("Reversed", ""));
        SpiritumCompat.loadOwners(spiritOwners, view.getString("SpiritOwners", ""));
<<<<<<< Updated upstream
<<<<<<< Updated upstream
>>>>>>> Stashed changes
=======
>>>>>>> Stashed changes
=======
>>>>>>> Stashed changes
    }

    @Override
    protected void writeCustomData(WriteView view) {
        view.putInt(MIN_X_KEY, this.dataTracker.get(MIN_X));
        view.putInt(MIN_Y_KEY, this.dataTracker.get(MIN_Y));
        view.putInt(MIN_Z_KEY, this.dataTracker.get(MIN_Z));
        view.putInt(MAX_X_KEY, this.dataTracker.get(MAX_X));
        view.putInt(MAX_Y_KEY, this.dataTracker.get(MAX_Y));
        view.putInt(MAX_Z_KEY, this.dataTracker.get(MAX_Z));
        view.putInt(FADE_TICKS_KEY, this.dataTracker.get(FADE_TICKS));
        view.putBoolean(EXALTED_KEY, isExalted());
<<<<<<< Updated upstream
<<<<<<< Updated upstream
<<<<<<< Updated upstream
=======
=======
>>>>>>> Stashed changes
=======
>>>>>>> Stashed changes
        view.putLong("OpenedAt", openedAt);
        view.putLong("CrunchEnd", crunchEnd);
        view.putString("CrunchOriginal", crunchOriginal == null ? "" : RoomPersistence.boxToString(crunchOriginal));
        view.putString("Reversed", RoomPersistence.uuidsToString(reversedEntities));
        view.putString("SpiritOwners", SpiritumCompat.saveOwners(spiritOwners));
<<<<<<< Updated upstream
<<<<<<< Updated upstream
>>>>>>> Stashed changes
=======
>>>>>>> Stashed changes
=======
>>>>>>> Stashed changes
    }

    private void reverseEffectsForNewEntrants(ServerWorld world) {
        Collection<LivingEntity> entities = world.getEntitiesByClass(
                LivingEntity.class,
                getEffectBounds(),
<<<<<<< Updated upstream
                entity -> entity.isAlive() && reversedEntities.add(entity.getUuid())
=======
                entity -> entity.isAlive() && !Immunity.isImmune(entity) && reversedEntities.add(entity.getUuid())
>>>>>>> Stashed changes
        );
        for (LivingEntity entity : entities) {
            StatusEffectInstance[] effects = entity.getStatusEffects().toArray(StatusEffectInstance[]::new);
            ModStatusEffects.runWithoutRoomReversal(() -> {
                entity.clearStatusEffects();
                entity.clearStatusEffects();
                for (StatusEffectInstance effect : effects) {
<<<<<<< Updated upstream
=======
                    if (effect.getEffectType().equals(StatusEffects.GLOWING) && effect.isInfinite() && effect.isAmbient()) {
                        entity.addStatusEffect(effect);
                        continue;
                    }
>>>>>>> Stashed changes
                    entity.addStatusEffect(isExalted() ? ModStatusEffects.shift(effect) : ModStatusEffects.reverse(effect));
                }
            });
        }
    }

    private void setRoomBounds(int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
        this.dataTracker.set(MIN_X, minX);
        this.dataTracker.set(MIN_Y, minY);
        this.dataTracker.set(MIN_Z, minZ);
        this.dataTracker.set(MAX_X, maxX);
        this.dataTracker.set(MAX_Y, maxY);
        this.dataTracker.set(MAX_Z, maxZ);
        this.setPos((minX + maxX) * 0.5D, (minY + maxY) * 0.5D, (minZ + maxZ) * 0.5D);
        refreshRoomBoundingBox();
    }

    private void refreshRoomBoundingBox() {
        this.setBoundingBox(getRoomBounds());
    }

    private void tickFadeOut() {
        int fadeTicks = this.dataTracker.get(FADE_TICKS);
        if (fadeTicks <= 0 || this.getEntityWorld().isClient()) {
            return;
        }
        if (fadeTicks <= 1) {
            this.discard();
        } else {
            this.dataTracker.set(FADE_TICKS, fadeTicks - 1);
        }
    }
}
