package cn.coostack.cooparticlesapi.mixin.events.entity.living;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.entity.living.AnimalTameEvent;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 在所有者信息写入后通知监听器。 */
@Mixin(TamableAnimal.class)
abstract class AnimalTameMixin {
    @Inject(method = "tame(Lnet/minecraft/world/entity/player/Player;)V", at = @At("TAIL"))
    private void afterTame(Player player, CallbackInfo ci) {
        CooEventBus.call(new AnimalTameEvent((TamableAnimal) (Object) this, player));
    }
}
