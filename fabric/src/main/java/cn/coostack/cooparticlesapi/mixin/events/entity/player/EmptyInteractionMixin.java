package cn.coostack.cooparticlesapi.mixin.events.entity.player;

import cn.coostack.cooparticlesapi.listener.StructureInteractionEvents;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 与原版空挥、逐手判空分支同步，不拦截输入。 */
@Mixin(Minecraft.class)
abstract class EmptyInteractionMixin {
    @Inject(method = "startAttack", at = @At(value = "INVOKE", shift = At.Shift.AFTER,
            target = "Lnet/minecraft/client/player/LocalPlayer;resetAttackStrengthTicker()V"))
    private void leftEmpty(CallbackInfoReturnable<Boolean> cir) {
        StructureInteractionEvents.leftEmpty(((Minecraft) (Object) this).player);
    }

    // 第一次判空位于方块交互成功分支，第二次才是物品使用前检查。
    @ModifyExpressionValue(method = "startUseItem", at = @At(value = "INVOKE", ordinal = 1,
            target = "Lnet/minecraft/world/item/ItemStack;isEmpty()Z"))
    private boolean rightEmpty(boolean empty, @Local InteractionHand hand) {
        Minecraft client = (Minecraft) (Object) this;
        StructureInteractionEvents.rightEmpty(client.player, hand, empty, client.hitResult);
        return empty;
    }
}
