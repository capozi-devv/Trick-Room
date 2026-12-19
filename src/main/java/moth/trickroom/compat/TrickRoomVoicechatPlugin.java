package moth.trickroom.compat;

import de.maxhenkel.voicechat.api.VoicechatApi;
import de.maxhenkel.voicechat.api.VoicechatConnection;
import de.maxhenkel.voicechat.api.VoicechatPlugin;
import de.maxhenkel.voicechat.api.events.EventRegistration;
import de.maxhenkel.voicechat.api.events.MicrophonePacketEvent;
import moth.trickroom.effect.ModStatusEffects;
import net.minecraft.server.network.ServerPlayerEntity;

public class TrickRoomVoicechatPlugin implements VoicechatPlugin {
    @Override
    public String getPluginId() {
        return "trickroom";
    }

    @Override
    public void initialize(VoicechatApi api) {
    }

    @Override
    public void registerEvents(EventRegistration registration) {
        registration.registerEvent(MicrophonePacketEvent.class, this::onMicrophone);
    }

    private void onMicrophone(MicrophonePacketEvent event) {
        VoicechatConnection sender = event.getSenderConnection();
        if (sender == null) {
            return;
        }
        if (sender.getPlayer().getPlayer() instanceof ServerPlayerEntity player
                && player.hasStatusEffect(ModStatusEffects.IMMOBILIZED)) {
            event.cancel();
        }
    }
}