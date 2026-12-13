package cn.coostack.cooparticlesapi.mixin.events.entity.living;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.entity.living.LivingSwapHandsEvent;
import cn.coostack.cooparticlesapi.event.events.entity.living.LivingUseTotemEvent;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
abstract class LivingHandsMixin {
    @WrapOperation(method = "checkTotemDeathProtection", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z"))
    private boolean tryTotem(ItemStack stack, Item item, Operation<Boolean> original, DamageSource source, @Local InteractionHand hand) {
        return original.call(stack, item) && !CooEventBus.call(new LivingUseTotemEvent((LivingEntity) (Object) this, source, stack, hand)).isCancelled();
    }

    @Inject(method = "swapHandItems", at = @At("HEAD"), cancellable = true)
    private void swapHands(CallbackInfo ci) {
        LivingEntity living = (LivingEntity) (Object) this;
        var event = CooEventBus.call(new LivingSwapHandsEvent(living, living.getOffhandItem(), living.getMainHandItem()));
        ci.cancel();
        if (event.isCancelled()) return;
        living.setItemSlot(EquipmentSlot.OFFHAND, event.getItemSwappedToOffHand());
        living.setItemSlot(EquipmentSlot.MAINHAND, event.getItemSwappedToMainHand());
    }
}
