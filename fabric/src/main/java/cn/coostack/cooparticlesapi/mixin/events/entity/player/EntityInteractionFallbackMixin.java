package cn.coostack.cooparticlesapi.mixin.events.entity.player;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.entity.player.PlayerUseEntityEvent;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Fabric 客户端只在精确交互前调用原生回调；普通交互回落发生在发包后。 */
@Mixin(MultiPlayerGameMode.class)
abstract class EntityInteractionFallbackMixin {
    @Inject(method = "interact", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Player;interactOn(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;"), cancellable = true)
    private void fallback(Player player, Entity target, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        var result = CooEventBus.call(new PlayerUseEntityEvent(player, hand, target)).getResult();
        if (result != InteractionResult.PASS) cir.setReturnValue(result);
    }
}
