package cn.coostack.cooparticlesapi.mixin.events.entity.living;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.entity.living.LivingEntityUseItemEvent;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 对齐 NeoForge 21.1.200 的持续使用物品调用点，不在通用停止清理方法重复发布。 */
@Mixin(LivingEntity.class)
abstract class LivingItemUseMixin {
    @Shadow protected int useItemRemaining;
    @Shadow protected abstract void completeUsingItem();

    @Inject(method = "startUsingItem(Lnet/minecraft/world/InteractionHand;)V", cancellable = true,
            at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/LivingEntity;useItem:Lnet/minecraft/world/item/ItemStack;", opcode = 181))
    private void beforeStart(InteractionHand hand, CallbackInfo ci, @Local ItemStack item, @Share("duration") LocalIntRef duration) {
        LivingEntity living = (LivingEntity) (Object) this;
        var event = CooEventBus.call(new LivingEntityUseItemEvent.Start(living, item, hand, item.getUseDuration(living)));
        if (event.isCancelled() || event.getDuration() < 0) ci.cancel();
        else duration.set(event.getDuration());
    }

    @WrapOperation(method = "startUsingItem(Lnet/minecraft/world/InteractionHand;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getUseDuration(Lnet/minecraft/world/entity/LivingEntity;)I"))
    private int useDuration(ItemStack item, LivingEntity living, Operation<Integer> original, @Share("duration") LocalIntRef duration) {
        return duration.get();
    }

    @WrapOperation(method = "updateUsingItem(Lnet/minecraft/world/item/ItemStack;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;onUseTick(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;I)V"))
    private void updateItem(ItemStack item, Level level, LivingEntity living, int remaining, Operation<Void> original) {
        if (!item.isEmpty()) {
            var event = CooEventBus.call(new LivingEntityUseItemEvent.Tick(living, item, living.getUsedItemHand(), remaining));
            useItemRemaining = event.isCancelled() ? -1 : event.getDuration();
        }
        if (useItemRemaining > 0) original.call(item, level, living, useItemRemaining);
    }

    // 原版只处理递减后恰好为零的情况；负值在尾部补齐，正常完成会清零而不会再进入此分支。
    @Inject(method = "updateUsingItem(Lnet/minecraft/world/item/ItemStack;)V", at = @At("TAIL"))
    private void completeNegative(ItemStack item, CallbackInfo ci) {
        if (useItemRemaining < 0 && !((LivingEntity) (Object) this).level().isClientSide && !item.useOnRelease()) {
            completeUsingItem();
        }
    }

    @WrapOperation(method = "releaseUsingItem()V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;releaseUsing(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;I)V"))
    private void releaseItem(ItemStack item, Level level, LivingEntity living, int remaining, Operation<Void> original) {
        var event = CooEventBus.call(new LivingEntityUseItemEvent.Stop(living, item, living.getUsedItemHand(), remaining));
        if (!event.isCancelled()) original.call(item, level, living, living.getUseItemRemainingTicks());
    }

    @WrapOperation(method = "completeUsingItem()V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;finishUsingItem(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;)Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack finishItem(ItemStack item, Level level, LivingEntity living, Operation<ItemStack> original) {
        ItemStack copy = item.copy();
        int remaining = living.getUseItemRemainingTicks();
        ItemStack result = original.call(item, level, living);
        return CooEventBus.call(new LivingEntityUseItemEvent.Finish(living, copy, living.getUsedItemHand(), remaining, result)).getResultStack();
    }
}
