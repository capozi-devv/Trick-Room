package moth.trickroom.util;

import moth.trickroom.TrickRoomMod;
import net.minecraft.advancement.AdvancementEntry;
import net.minecraft.server.network.ServerPlayerEntity;

public final class ModAdvancements {
    private ModAdvancements() {
    }

    public static void grant(ServerPlayerEntity player, String path) {
        if (player.getEntityWorld().getServer() == null) {
            return;
        }
        AdvancementEntry entry = player.getEntityWorld().getServer().getAdvancementLoader().get(TrickRoomMod.id(path));
        if (entry != null) {
            player.getAdvancementTracker().grantCriterion(entry, "done");
        }
    }
}
