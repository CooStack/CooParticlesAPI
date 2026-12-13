package cn.coostack.cooparticlesapi.mixin.events.entity.living;

import cn.coostack.cooparticlesapi.FabricEffectCure;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.HoneyBottleItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(HoneyBottleItem.class)
abstract class HoneyCureMixin {
    @WrapOperation(method = "finishUsingItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;removeEffect(Lnet/minecraft/core/Holder;)Z"))
    private boolean honey(LivingEntity living, Holder<MobEffect> effect, Operation<Boolean> original) {
        return FabricEffectCure.withSource("honey", () -> original.call(living, effect));
    }
}
