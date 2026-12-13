package cn.coostack.cooparticlesapi.mixin.events.entity;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.entity.EntityTeleportEvent;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalDoubleRef;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ChorusFruitItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 紫颂果在下车后、读取随机目标前检查本次尝试。 */
@Mixin(ChorusFruitItem.class)
class ChorusFruitMixin {
    /** 取消直接返回消费后的堆栈，不能仅让单次随机传送失败。 */
    @Inject(method = "finishUsingItem(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;)Lnet/minecraft/world/item/ItemStack;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;position()Lnet/minecraft/world/phys/Vec3;"), cancellable = true)
    private void chorus(CallbackInfoReturnable<ItemStack> cir, @Local(argsOnly = true) LivingEntity living,
                        @Local(index = 4) ItemStack result, @Local(index = 6) LocalDoubleRef x,
                        @Local(index = 8) LocalDoubleRef y, @Local(index = 10) LocalDoubleRef z) {
        var event = CooEventBus.call(new EntityTeleportEvent.ChorusFruit(living, new Vec3(x.get(), y.get(), z.get())));
        if (event.isCancelled()) {
            cir.setReturnValue(result);
            return;
        }
        x.set(event.getTargetX());
        y.set(event.getTargetY());
        z.set(event.getTargetZ());
    }
}
