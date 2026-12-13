package cn.coostack.cooparticlesapi.mixin.events.entity.player;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.entity.living.LivingSwapHandsEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.InteractionHand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
abstract class ServerSwapHandsMixin {
    @Shadow public ServerPlayer player;

    @Inject(method = "handlePlayerAction", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;setItemInHand(Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/item/ItemStack;)V", ordinal = 0), cancellable = true)
    private void swapHands(CallbackInfo ci) {
        var event = CooEventBus.call(new LivingSwapHandsEvent(player, player.getOffhandItem(), player.getMainHandItem()));
        ci.cancel();
        if (event.isCancelled()) return;
        player.setItemInHand(InteractionHand.OFF_HAND, event.getItemSwappedToOffHand());
        player.setItemInHand(InteractionHand.MAIN_HAND, event.getItemSwappedToMainHand());
        player.stopUsingItem();
    }
}
