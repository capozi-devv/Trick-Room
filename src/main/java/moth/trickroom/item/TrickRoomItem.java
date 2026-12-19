package moth.trickroom.item;

import moth.trickroom.effect.ModStatusEffects;
import moth.trickroom.entity.TrickRoomCollision;
import moth.trickroom.entity.TrickRoomEntity;
import moth.trickroom.network.TrickRoomFlashPacket;
import moth.trickroom.sound.ModSounds;
import moth.trickroom.util.TrickRoomNbt;
import moth.trickroom.util.Immunity;
import net.minecraft.component.type.TooltipDisplayComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.world.World;
import org.jspecify.annotations.Nullable;
import net.minecraft.entity.EquipmentSlot;

import java.text.DecimalFormat;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

public class TrickRoomItem extends Item {
    public static final String ABILITY_MODE_KEY = "TrickRoomAbilityMode";

    public static final String TEMPORARY_KEY = "temporary";
    private static final String ROOM_UUID_KEY = "TrickRoomUuid";
    public static final String MULTIPLIER_KEY = "Multiplier";
    private static final int SWAP_MODE = 0;
    private static final int PUSH_MODE = 1;
    private static final int FREEZE_MODE = 2;
    private static final int COLLAPSE_MODE = 3;

    public TrickRoomItem(Settings settings) {
        super(settings);
    }

    @Override
    public ItemStack getDefaultStack() {
        ItemStack stack = new ItemStack(this);
        NbtCompound nbt = TrickRoomNbt.getOrCreate(stack);
        nbt.putInt(ABILITY_MODE_KEY, SWAP_MODE);
        nbt.putFloat(MULTIPLIER_KEY, 1);
        TrickRoomNbt.set(stack, nbt);
        return stack;
    }

    @Override
    public void onCraftByPlayer(ItemStack stack, PlayerEntity player) {
        super.onCraftByPlayer(stack, player);
        NbtCompound nbt = TrickRoomNbt.getOrCreate(stack);
        nbt.putBoolean(TEMPORARY_KEY, true);
        TrickRoomNbt.set(stack, nbt);
    }

    @Override
    public ItemStack getRecipeRemainder(ItemStack stack) {
        return getDefaultStack();
    }

    @Override
    @SuppressWarnings("deprecation")
    public void appendTooltip(ItemStack stack, TooltipContext context, TooltipDisplayComponent displayComponent,
                              Consumer<Text> tooltip, TooltipType type) {
        Text mode = switch (getAbilityMode(stack)) {
            case PUSH_MODE -> Text.literal("[Push]").formatted(Formatting.AQUA);
            case FREEZE_MODE -> this instanceof ExaltedTrickRoomItem
                    ? Text.literal("[Crunch]").formatted(Formatting.DARK_RED)
                    : Text.literal("[Freeze]").formatted(Formatting.DARK_PURPLE);
<<<<<<< Updated upstream
            default -> Text.literal("[Swap]").formatted(Formatting.GOLD);
=======
            default -> this instanceof ExaltedTrickRoomItem
                    ? Text.literal("[Rewind]").formatted(Formatting.RED)
                    : Text.literal("[Swap]").formatted(Formatting.GOLD);
>>>>>>> Stashed changes
        };
        tooltip.accept(Text.translatable("tooltip.trickroom.trick_room").formatted(Formatting.GRAY).append(mode));
        if (isTemporary(stack)) {
            tooltip.accept(Text.literal("Fragile").formatted(Formatting.DARK_GRAY, Formatting.ITALIC));
        }
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        if (!(world instanceof ServerWorld serverWorld)) return ActionResult.SUCCESS;
        ItemStack stack = user.getStackInHand(hand);
        if (user.isSneaking()) {
            toggleRoom(world, user, stack);
            return ActionResult.SUCCESS;
        }


        TrickRoomEntity room = findBoundRoom(serverWorld, stack);
        if (room == null) {
            clearBoundRoom(stack);
            return ActionResult.FAIL;
        }
        int mode = getAbilityMode(stack);
        boolean crunch = mode == FREEZE_MODE && this instanceof ExaltedTrickRoomItem;
        boolean activated = activateMode(serverWorld, user, room, mode);
        if (activated && !user.getAbilities().creativeMode) {
<<<<<<< Updated upstream
            int cd = crunch ? moth.trickroom.ability.Crunch.SHRUNK_TICKS + moth.trickroom.ability.Crunch.COOLDOWN_TICKS
=======
            boolean rewind = mode == SWAP_MODE && this instanceof ExaltedTrickRoomItem;
            int cd = crunch ? moth.trickroom.ability.Crunch.SHRUNK_TICKS + moth.trickroom.ability.Crunch.COOLDOWN_TICKS
                    : rewind ? moth.trickroom.ability.Rewind.COOLDOWN_TICKS
>>>>>>> Stashed changes
                    : Math.round(300 * getSizeMultiplier(stack));
            user.getItemCooldownManager().set(stack, cd);
            if (crunch) {
                NbtCompound nbt = TrickRoomNbt.getOrCreate(stack);
                nbt.putLong("CrunchReadyAt", serverWorld.getTime() + cd);
                TrickRoomNbt.set(stack, nbt);
            }
        }
        return activated ? ActionResult.SUCCESS_SERVER : ActionResult.PASS;
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        PlayerEntity player = context.getPlayer();
        if (player == null) {
            return ActionResult.PASS;
        }
        if (player.isSneaking()) {
            toggleRoom(context.getWorld(), player, context.getStack());
            return ActionResult.SUCCESS;
        }
        return use(context.getWorld(), player, context.getHand());
    }
    private boolean activateMode(ServerWorld world, PlayerEntity user, TrickRoomEntity room, int mode) {
        return switch (mode) {
            case PUSH_MODE -> pushEntities(world, user, room);
            case FREEZE_MODE -> this instanceof ExaltedTrickRoomItem
                    ? moth.trickroom.ability.Crunch.cast(world, user, room)
                    : freezePlayers(world, user, room);
<<<<<<< Updated upstream
            default -> swapWithRandomLivingEntity(world, user, room);
=======
            default -> this instanceof ExaltedTrickRoomItem
                    ? moth.trickroom.ability.Rewind.cast(world, user, room)
                    : swapWithRandomLivingEntity(world, user, room);
>>>>>>> Stashed changes
        };
    }
    private boolean swapWithRandomLivingEntity(ServerWorld world, PlayerEntity user, TrickRoomEntity room) {
        List<LivingEntity> targets = world.getEntitiesByClass(
                LivingEntity.class,
                room.getRoomBounds().contract(1.0D),
                entity -> entity.isAlive() && entity != user && !Immunity.isImmune(entity)
        );
        if (targets.isEmpty()) {
            return false;
        }

        LivingEntity target = targets.get(world.random.nextInt(targets.size()));
        double userX = user.getX();
        double userY = user.getY();
        double userZ = user.getZ();
        user.requestTeleport(target.getX(), target.getY(), target.getZ());
        target.requestTeleport(userX, userY, userZ);
        return true;
    }

    private static final float PUSH_FALL_DISTANCE = 8.0F;

    private boolean pushEntities(ServerWorld world, PlayerEntity user, TrickRoomEntity room) {
        List<Entity> entities = world.getOtherEntities(user, room.getRoomBounds(),
                entity -> entity.isAlive() && !Immunity.isImmune(entity)
                        && !(entity instanceof PlayerEntity target && (target.isCreative() || target.isSpectator())));
        if (entities.isEmpty()) {
            return false;
        }
        for (Entity entity : entities) {
            entity.setVelocity(user.getRotationVector().multiply(5.0D));
            entity.velocityDirty = true;
            if (entity instanceof LivingEntity) {
                entity.fallDistance = Math.max(entity.fallDistance, PUSH_FALL_DISTANCE);
            }
            if (entity instanceof ServerPlayerEntity target) {
                target.networkHandler.sendPacket(new EntityVelocityUpdateS2CPacket(target));
            }
        }
        return true;
    }

    private boolean freezePlayers(ServerWorld world, PlayerEntity user, TrickRoomEntity room) {
        List<PlayerEntity> targets = world.getEntitiesByClass(
                PlayerEntity.class,
                room.getRoomBounds(),
                entity -> entity.isAlive() && !Immunity.isImmune(entity)
        );
        if (targets.isEmpty()) {
            return false;
        }
        for (PlayerEntity target : targets) {
            target.addStatusEffect(new StatusEffectInstance(ModStatusEffects.IMMOBILIZED, 140));
            target.getEntityWorld().playSound(null, target.getBlockPos(), SoundEvents.ENTITY_PLAYER_HURT_FREEZE, SoundCategory.PLAYERS);
        }
        return true;
    }

    private void toggleRoom(World world, PlayerEntity player, ItemStack stack) {
        if (!(world instanceof ServerWorld serverWorld)) {
            return;
        }

        if (discardBoundRoom(serverWorld, stack)) {
            if (!player.getAbilities().creativeMode) {
                player.getItemCooldownManager().set(stack, Math.round(6000 * getSizeMultiplier(stack)));
                if (isTemporary(stack)) {
                    serverWorld.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_ITEM_BREAK.value(), SoundCategory.PLAYERS, 1.0F, 1.0F);
                }

            }
            return;
        }
        boolean exalted = this instanceof ExaltedTrickRoomItem;
        TrickRoomEntity room = TrickRoomEntity.create(serverWorld, player.getBlockPos());
        room.setExalted(exalted);
        if (serverWorld.spawnEntity(room)) {
            NbtCompound nbt = TrickRoomNbt.getOrCreate(stack);
            TrickRoomNbt.putUuid(nbt, ROOM_UUID_KEY, room.getUuid());
            TrickRoomNbt.set(stack, nbt);
            serverWorld.playSound(null, room.getBlockPos(), exalted ? ModSounds.EXALTED_TRICK_ROOM_SPAWN : ModSounds.TRICK_ROOM_SPAWN, SoundCategory.PLAYERS, 7.0F, 1.0F);
            TrickRoomFlashPacket.sendToNearby(serverWorld, player, exalted);
            room.unaffected = stack.get(DataComponentTypeInit.UNAFFECTED_PLAYERS);
            if (exalted) {
                EchoOfTheRetrosonusItem.grant(player, room.getUuid());
<<<<<<< Updated upstream
<<<<<<< Updated upstream
<<<<<<< Updated upstream
=======
                moth.trickroom.compat.SpiritumCompat.onRoomOpened(room, stack);
>>>>>>> Stashed changes
=======
                moth.trickroom.compat.SpiritumCompat.onRoomOpened(room, stack);
>>>>>>> Stashed changes
=======
                moth.trickroom.compat.SpiritumCompat.onRoomOpened(room, stack);
>>>>>>> Stashed changes
            }
        }

        if (!player.getAbilities().creativeMode) {
            player.getItemCooldownManager().set(stack, 20);
        }
    }

    public static boolean discardBoundRoom(World world, ItemStack stack) {
        NbtCompound nbt = TrickRoomNbt.get(stack);
        if (nbt == null || !TrickRoomNbt.containsUuid(nbt, ROOM_UUID_KEY)) {
            return false;
        }

        UUID roomUuid = TrickRoomNbt.getUuid(nbt, ROOM_UUID_KEY);
        if (world instanceof ServerWorld serverWorld) {
            MinecraftServer server = serverWorld.getServer();
            for (ServerWorld candidateWorld : server.getWorlds()) {
                Entity entity = candidateWorld.getEntity(roomUuid);
                if (entity instanceof TrickRoomEntity room) {
                    room.beginFadeOut();
                    EchoOfTheRetrosonusItem.revoke(server, roomUuid);
                    if (isTemporary(stack)) {
                        stack.decrement(1);
                    }
                    clearBoundRoom(stack);
                    return true;
                }
            }
        }

        clearBoundRoom(stack);
        return false;
    }
    @Override
    public void inventoryTick(ItemStack stack, ServerWorld world, Entity entity, @Nullable EquipmentSlot slot) {
<<<<<<< Updated upstream
<<<<<<< Updated upstream
        TrickRoomEntity room = findBoundRoom(world, stack);
        if (room != null) {
            int timeLeft = 12000 - room.age;
            if (timeLeft > 0) {
            int minutes = (int) Math.floor((double) timeLeft / 1200);
            int seconds = (timeLeft - (minutes * 1200)) / 20;
            String countdown = (minutes > 0 ? minutes + "m" : "") + " " + (seconds > 0 ? seconds + "s" : "");
            if (room.getDataTracker().get(room.EXALTED)) {
                if (entity instanceof PlayerEntity player) {
                    player.sendMessage(Text.translatable("tip.timer", "§4" + countdown), true);
                }
            }

            }

        }

=======
=======
>>>>>>> Stashed changes
        NbtCompound nbt = TrickRoomNbt.get(stack);
        if (nbt != null && entity instanceof PlayerEntity player) {
            long left = nbt.getLong("CrunchReadyAt", 0L) - world.getTime();
            if (left > 0 && !player.getItemCooldownManager().isCoolingDown(stack)) {
                player.getItemCooldownManager().set(stack, (int) left);
            }
        }
        TrickRoomEntity room = findBoundRoom(world, stack);
        if (room != null && room.isExalted() && entity instanceof PlayerEntity player) {
            int timeLeft = room.ticksLeft(world.getTime());
            if (timeLeft > 0) {
                int minutes = timeLeft / 1200;
                int seconds = (timeLeft % 1200) / 20;
                String countdown = (minutes > 0 ? minutes + "m " : "") + seconds + "s";
                player.sendMessage(Text.translatable("tip.timer", "§4" + countdown), true);
            }
        }
<<<<<<< Updated upstream
>>>>>>> Stashed changes
=======
>>>>>>> Stashed changes
    }

    private static TrickRoomEntity findBoundRoom(ServerWorld world, ItemStack stack) {
        NbtCompound nbt = TrickRoomNbt.get(stack);
        if (nbt == null || !TrickRoomNbt.containsUuid(nbt, ROOM_UUID_KEY)) {
            return null;
        }
        UUID roomUuid = TrickRoomNbt.getUuid(nbt, ROOM_UUID_KEY);
        MinecraftServer server = world.getServer();
        for (ServerWorld candidateWorld : server.getWorlds()) {
            Entity entity = candidateWorld.getEntity(roomUuid);
            if (entity instanceof TrickRoomEntity room && !room.isFadingOut()) {
                return room;
            }
        }
        return null;
    }

    private static void clearBoundRoom(ItemStack stack) {
        NbtCompound nbt = TrickRoomNbt.get(stack);
        if (nbt == null) {
            return;
        }
        nbt.remove(ROOM_UUID_KEY);
        TrickRoomNbt.set(stack, nbt);
    }

    private static int getAbilityMode(ItemStack stack) {
        NbtCompound nbt = TrickRoomNbt.get(stack);
        return nbt == null ? SWAP_MODE : nbt.getInt(ABILITY_MODE_KEY, SWAP_MODE);
    }
    private static float getSizeMultiplier(ItemStack stack) {
        NbtCompound nbt = TrickRoomNbt.get(stack);
        return nbt == null ? 1 : nbt.getFloat(MULTIPLIER_KEY, 1);
    }

    private static boolean isTemporary(ItemStack stack) {
        NbtCompound nbt = TrickRoomNbt.get(stack);
        return nbt != null && nbt.getBoolean(TEMPORARY_KEY, false);
    }
}
