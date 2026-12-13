package cn.coostack.cooparticlesapi.mixin.events.entity.player;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.entity.player.PlayerPickupXpEvent;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 在经验球通过拾取冷却检查后、写入冷却前允许取消。 */
@Mixin(ExperienceOrb.class)
abstract class PlayerOrbMixin {
    @Inject(method = "playerTouch", at = @At(value = "FIELD", opcode = Opcodes.PUTFIELD,
            target = "Lnet/minecraft/world/entity/player/Player;takeXpDelay:I"), cancellable = true)
    private void pickup(Player player, CallbackInfo ci) {
        if (CooEventBus.call(new PlayerPickupXpEvent(player, (ExperienceOrb) (Object) this)).isCancelled()) ci.cancel();
    }
}
