package moth.trickroom.item;

import moth.trickroom.TrickRoomMod;
<<<<<<< Updated upstream
import moth.trickroom.entity.TrickRoomEntity;
import moth.trickroom.util.TrickRoomNbt;
=======
import net.minecraft.entity.damage.DamageSource;
import moth.trickroom.entity.TrickRoomEntity;
import moth.trickroom.util.TrickRoomNbt;
import moth.trickroom.network.ImmunitySyncPacket;
import moth.trickroom.util.Immunity;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
>>>>>>> Stashed changes
import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
<<<<<<< Updated upstream
=======
import net.minecraft.entity.LivingEntity;
>>>>>>> Stashed changes
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ToolMaterial;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class EchoOfTheRetrosonusItem extends Item {
    private static final String ROOM_KEY = "EchoRoom";
    private static final String OWNER_KEY = "EchoOwner";
<<<<<<< Updated upstream
    // gives a freshly joined player's room time to load before the sword becomes an orphan
    private static final int LOAD_GRACE_TICKS = 100;
    private static final double ATTACK_DAMAGE = 8.5D - 1.0D;
    private static final double ATTACK_SPEED = 1.5D - 4.0D;
=======
    private static final int LOAD_GRACE_TICKS = 100;   // gives a freshly joined player's room time to load before the sword becomes an orphan
    private static final float BASE_DAMAGE = 8.0F;
    private static final float MARKED_DAMAGE = 10.0F;
    private static final double ATTACK_DAMAGE = BASE_DAMAGE - 1.0D;
    private static final double ATTACK_SPEED = 1.4D - 4.0D;
>>>>>>> Stashed changes
    private static final double EXTRA_REACH = 0.5D;

    public EchoOfTheRetrosonusItem(Settings settings) {
        super(settings);
    }

    public static Settings settings(Settings base) {
        return base
                .sword(ToolMaterial.NETHERITE, 3.5F, -2.5F)
                .fireproof()
                .attributeModifiers(AttributeModifiersComponent.builder()
                        .add(EntityAttributes.ATTACK_DAMAGE,
                                new EntityAttributeModifier(Item.BASE_ATTACK_DAMAGE_MODIFIER_ID, ATTACK_DAMAGE, EntityAttributeModifier.Operation.ADD_VALUE),
                                AttributeModifierSlot.MAINHAND)
                        .add(EntityAttributes.ATTACK_SPEED,
                                new EntityAttributeModifier(Item.BASE_ATTACK_SPEED_MODIFIER_ID, ATTACK_SPEED, EntityAttributeModifier.Operation.ADD_VALUE),
                                AttributeModifierSlot.MAINHAND)
                        .add(EntityAttributes.ENTITY_INTERACTION_RANGE,
                                new EntityAttributeModifier(TrickRoomMod.id("retrosonus_reach"), EXTRA_REACH, EntityAttributeModifier.Operation.ADD_VALUE),
                                AttributeModifierSlot.MAINHAND)
                        .build());
    }

    public static void grant(PlayerEntity player, UUID roomUuid) {
        ItemStack sword = new ItemStack(ModItems.ECHO_OF_THE_RETROSONUS);
        NbtCompound nbt = TrickRoomNbt.getOrCreate(sword);
        TrickRoomNbt.putUuid(nbt, ROOM_KEY, roomUuid);
        TrickRoomNbt.putUuid(nbt, OWNER_KEY, player.getUuid());
        TrickRoomNbt.set(sword, nbt);
        if (player.getInventory().insertStack(sword)) {
            return;
        }
        if (player.getOffHandStack().isEmpty()) {
            player.equipStack(EquipmentSlot.OFFHAND, sword);
            return;
        }
        player.sendMessage(Text.literal("The Echo finds no space to take form... This doesnt work capozi stinks").formatted(Formatting.ITALIC, Formatting.GRAY), true);
    }

<<<<<<< Updated upstream
=======
    public static float markedBonus(ServerPlayerEntity target, DamageSource source) {
        if (Immunity.isImmune(target)) return 0.0F;
        if (!(source.getAttacker() instanceof LivingEntity attacker)) return 0.0F;
        ItemStack held = attacker.getMainHandStack();
        UUID roomUuid = held.isOf(ModItems.ECHO_OF_THE_RETROSONUS) ? readUuid(held, ROOM_KEY) : null;
        if (roomUuid == null) {
            return 0.0F;
        }
        for (ServerWorld world : attacker.getEntityWorld().getServer().getWorlds()) {
            if (world.getEntity(roomUuid) instanceof TrickRoomEntity room) {
                return room.spiritOwners.contains(target.getUuid()) ? MARKED_DAMAGE - BASE_DAMAGE : 0.0F;
            }
        }
        return 0.0F;
    }

>>>>>>> Stashed changes
    public static void revoke(MinecraftServer server, UUID roomUuid) {
        String room = roomUuid.toString();
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            for (int slot = 0; slot < player.getInventory().size(); slot++) {
                if (belongsTo(player.getInventory().getStack(slot), room)) {
                    player.getInventory().removeStack(slot);
                }
            }
            if (belongsTo(player.currentScreenHandler.getCursorStack(), room)) {
                player.currentScreenHandler.setCursorStack(ItemStack.EMPTY);
            }
        }
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerWorld world, Entity entity, @Nullable EquipmentSlot slot) {
        if (!(entity instanceof PlayerEntity player)) {
            return;
        }
        UUID roomUuid = readUuid(stack, ROOM_KEY);
        if (roomUuid == null || !player.getUuid().equals(readUuid(stack, OWNER_KEY))) {
            stack.setCount(0);
            return;
        }
        for (ServerWorld candidate : world.getServer().getWorlds()) {
            if (candidate.getEntity(roomUuid) instanceof TrickRoomEntity room) {
                if (room.isFadingOut()) {
                    stack.setCount(0);
                }
                return;
            }
        }
        if (player.age > LOAD_GRACE_TICKS) {
            stack.setCount(0);
        }
    }

    private static boolean belongsTo(ItemStack stack, String roomUuid) {
        if (!stack.isOf(ModItems.ECHO_OF_THE_RETROSONUS)) {
            return false;
        }
        UUID uuid = readUuid(stack, ROOM_KEY);
        return uuid != null && uuid.toString().equals(roomUuid);
    }

    @Nullable
    private static UUID readUuid(ItemStack stack, String key) {
        NbtCompound nbt = TrickRoomNbt.get(stack);
        if (nbt == null || !TrickRoomNbt.containsUuid(nbt, key)) {
            return null;
        }
        return TrickRoomNbt.getUuid(nbt, key);
    }
}
