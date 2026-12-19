package moth.trickroom.mixin;

import moth.trickroom.item.ModItems;
import net.minecraft.entity.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntity.class)
public abstract class EchoItemEntityMixin {
    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void trickroom$discardDroppedEcho(CallbackInfo ci) {
        ItemEntity item = (ItemEntity) (Object) this;
        if (!item.getEntityWorld().isClient() && item.getStack().isOf(ModItems.ECHO_OF_THE_RETROSONUS)) {
            item.discard();
<<<<<<< Updated upstream
            ci.cancel();
=======
            ci.cancel(); //Pretty sure this doesnt work idk why tho
>>>>>>> Stashed changes
        }
    }
}
