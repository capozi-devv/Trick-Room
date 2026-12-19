package moth.trickroom.item;

<<<<<<< Updated upstream
<<<<<<< Updated upstream
<<<<<<< Updated upstream
=======
=======
>>>>>>> Stashed changes
=======
>>>>>>> Stashed changes
import moth.trickroom.compat.SpiritumCompat;
import net.minecraft.component.type.TooltipDisplayComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.StackReference;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ClickType;
import net.minecraft.util.Formatting;
<<<<<<< Updated upstream
=======
import moth.trickroom.util.ModAdvancements;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.server.network.ServerPlayerEntity;
import org.jspecify.annotations.Nullable;
>>>>>>> Stashed changes

import java.util.List;
import java.util.function.Consumer;

<<<<<<< Updated upstream
<<<<<<< Updated upstream
>>>>>>> Stashed changes
=======
>>>>>>> Stashed changes
=======
>>>>>>> Stashed changes
public class ExaltedTrickRoomItem extends TrickRoomItem {
    public ExaltedTrickRoomItem(Settings settings) {
        super(settings);
    }
<<<<<<< Updated upstream
<<<<<<< Updated upstream
<<<<<<< Updated upstream
=======
=======
>>>>>>> Stashed changes
=======
>>>>>>> Stashed changes

    @Override
    public boolean onClicked(ItemStack holder, ItemStack cursor, Slot slot, ClickType click, PlayerEntity player,
                             StackReference cursorReference) {
        if (!SpiritumCompat.loaded() || !slot.canTakePartial(player)) {
            return false;
        }
        if (click == ClickType.LEFT && SpiritumCompat.isGem(cursor)) {
            if (!SpiritumCompat.storeGem(holder, cursor)) {
                return false;
            }
            cursor.decrement(1);
            player.playSound(SoundEvents.BLOCK_AMETHYST_BLOCK_PLACE, .8f, 2);
            sync(player, holder);
            slot.markDirty();
            return true;
        }
        if (click == ClickType.RIGHT && cursor.isEmpty()) {
            ItemStack gem = SpiritumCompat.takeLast(holder);
            if (gem.isEmpty()) {
                return false;
            }
            cursorReference.set(gem);
            player.playSound(SoundEvents.BLOCK_AMETHYST_BLOCK_HIT, .8f, 2);
            sync(player, holder);
            slot.markDirty();
            return true;
        }
        return false;
    }

    private static void sync(PlayerEntity player, ItemStack holder) {
        if (player.getEntityWorld() instanceof ServerWorld world) {
            SpiritumCompat.syncRoom(world.getServer(), holder);
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    public void appendTooltip(ItemStack stack, TooltipContext context, TooltipDisplayComponent displayComponent,
                              Consumer<Text> tooltip, TooltipType type) {
        super.appendTooltip(stack, context, displayComponent, tooltip, type);
        if (!SpiritumCompat.loaded()) {
            return;
        }
        List<SpiritumCompat.Entry> gems = SpiritumCompat.read(stack);
        tooltip.accept(Text.literal("Spirit Gems: " + gems.size() + "/" + SpiritumCompat.CAPACITY).formatted(Formatting.GREEN));
        for (int i = 0; i < Math.min(5, gems.size()); i++) {
            tooltip.accept(Text.literal(" " + gems.get(gems.size() - 1 - i).name()).formatted(Formatting.GRAY));
        }
        if (gems.size() > 5) {
            tooltip.accept(Text.literal(" +" + (gems.size() - 5) + " more").formatted(Formatting.DARK_GRAY));
        }
    }
<<<<<<< Updated upstream
<<<<<<< Updated upstream
>>>>>>> Stashed changes
=======
>>>>>>> Stashed changes
=======
    @Override
    public void inventoryTick(ItemStack stack, ServerWorld world, Entity entity, @Nullable EquipmentSlot slot) {
        super.inventoryTick(stack, world, entity, slot);
        if (SpiritumCompat.loaded() && entity instanceof ServerPlayerEntity player && world.getTime() % 20 == 0) {
            int count = SpiritumCompat.read(stack).size();
            if (count >= 10) {
                ModAdvancements.grant(player, "soul_collector");

                if (count >= 25) {
                    ModAdvancements.grant(player, "gem_hoarder");
                }

            }
            if (count >= 50) {
                ModAdvancements.grant(player, "choir_of_souls"); // Capozi if you ever read this please dm me why does my code work?
            }
        }
    }
>>>>>>> Stashed changes
}
