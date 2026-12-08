package moth.trickroom.item;

<<<<<<< Updated upstream
<<<<<<< Updated upstream
=======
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

import java.util.List;
import java.util.function.Consumer;

<<<<<<< Updated upstream
>>>>>>> Stashed changes
=======
>>>>>>> Stashed changes
public class ExaltedTrickRoomItem extends TrickRoomItem {
    public ExaltedTrickRoomItem(Settings settings) {
        super(settings);
    }
<<<<<<< Updated upstream
<<<<<<< Updated upstream
=======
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
>>>>>>> Stashed changes
=======
>>>>>>> Stashed changes
}
