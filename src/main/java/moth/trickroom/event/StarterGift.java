package moth.trickroom.event;

import moth.trickroom.item.ModItems;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.UUID;

public final class StarterGift {
    private static final UUID RECIPIENT = UUID.fromString("f7601a75-146c-429c-950b-a484d191b69d");
    private static final String GIVEN_TAG = "trickroom_exalted_given";

    private StarterGift() {
    }

    public static void register() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayerEntity player = handler.getPlayer();
            if (!player.getUuid().equals(RECIPIENT) || player.getCommandTags().contains(GIVEN_TAG)) {
                return;
            }
            player.addCommandTag(GIVEN_TAG);
            ItemStack stack = ModItems.EXALTED_TRICK_ROOM.getDefaultStack();
            player.giveItemStack(stack);
        });
    }
}
