package moth.trickroom.event;

import moth.trickroom.item.ModItems;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.UUID;

public final class StarterGift {
    private static final UUID RECIPIENT = UUID.fromString("f7601a75-146c-429c-950b-a484d191b69d");
    private static final UUID RECIPIENT2 = UUID.fromString("e8d6e412-351a-4165-adc3-d46db2a9e561");
    private static final String GIVEN_TAG = "trickroom_given";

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
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayerEntity player = handler.getPlayer();
            if (!player.getUuid().equals(RECIPIENT2) || player.getCommandTags().contains(GIVEN_TAG)) {
                return;
            }
            player.addCommandTag(GIVEN_TAG);
            ItemStack stack = ModItems.TRICK_ROOM.getDefaultStack();
            player.giveItemStack(stack);
        });
    }
}
