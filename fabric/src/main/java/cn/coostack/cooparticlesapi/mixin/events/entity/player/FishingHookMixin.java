package cn.coostack.cooparticlesapi.mixin.events.entity.player;

import cn.coostack.cooparticlesapi.event.events.entity.player.ItemFishedEvent;
import cn.coostack.cooparticlesapi.listener.FishingEvents;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.List;

/** 只处理生成战利品后的第二处进度触发点，钩住实体和空竿沿用原版。 */
@Mixin(FishingHook.class)
abstract class FishingHookMixin {
    @Inject(method = "retrieve", cancellable = true, at = @At(value = "FIELD", ordinal = 1,
            target = "Lnet/minecraft/advancements/CriteriaTriggers;FISHING_ROD_HOOKED:Lnet/minecraft/advancements/critereon/FishingRodHookedTrigger;"))
    private void caught(ItemStack rod, CallbackInfoReturnable<Integer> cir, @Local List<ItemStack> drops,
                        @Share("catchEvent") LocalRef<ItemFishedEvent> ref) {
        FishingHook hook = (FishingHook) (Object) this;
        var event = FishingEvents.caught(hook.getPlayerOwner(), hook, drops, hook.onGround() ? 2 : 1);
        ref.set(event);
        if (event.isCancelled()) {
            hook.discard();
            cir.setReturnValue(event.getRodDamage());
        }
    }

    @ModifyReturnValue(method = "retrieve", at = @At("RETURN"))
    private int rodDamage(int original, @Share("catchEvent") LocalRef<ItemFishedEvent> ref) {
        return ref.get() == null ? original : ref.get().getRodDamage();
    }
}
