package cn.coostack.cooparticlesapi.mixin.events.entity.player;

import cn.coostack.cooparticlesapi.event.events.entity.player.PlayerUseBlockEvent;
import cn.coostack.cooparticlesapi.listener.StructureInteractionEvents;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 仅在实际执行交互预测时派发，局部引用不跨调用共享。 */
@Mixin(MultiPlayerGameMode.class)
abstract class ClientBlockUseMixin {
    @Inject(method = "performUseItemOn", at = @At("HEAD"), cancellable = true)
    private void beforeUse(LocalPlayer player, InteractionHand hand, BlockHitResult hit,
                           CallbackInfoReturnable<InteractionResult> cir, @Share("blockUse") LocalRef<PlayerUseBlockEvent> ref) {
        var event = StructureInteractionEvents.block(player, hand, hit);
        ref.set(event);
        if (event.getResult() != InteractionResult.PASS) cir.setReturnValue(event.getResult());
    }

    @ModifyVariable(method = "performUseItemOn", at = @At("STORE"), ordinal = 1)
    private boolean skipBlock(boolean skip, @Share("blockUse") LocalRef<PlayerUseBlockEvent> ref) {
        return StructureInteractionEvents.skip(ref.get().getUseBlock(), skip);
    }

    @ModifyExpressionValue(method = "performUseItemOn", at = {
            @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;isEmpty()Z", ordinal = 2),
            @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemCooldowns;isOnCooldown(Lnet/minecraft/world/item/Item;)Z")})
    private boolean skipItem(boolean skip, @Share("blockUse") LocalRef<PlayerUseBlockEvent> ref) {
        return StructureInteractionEvents.skip(ref.get().getUseItem(), skip);
    }
}
