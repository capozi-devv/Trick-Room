package moth.trickroom.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import moth.trickroom.item.EchoOfTheRetrosonusItem;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ServerPlayerEntity.class)
public abstract class EchoDamageMixin {
    @WrapMethod(method = "damage")
    private boolean trickroom$echoMarkedBonus(ServerWorld world, DamageSource source, float amount, Operation<Boolean> original) {
        float bonus = EchoOfTheRetrosonusItem.markedBonus((ServerPlayerEntity) (Object) this, source);
        return original.call(world, source, amount + bonus);
    }
}
