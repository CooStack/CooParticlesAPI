package cn.coostack.cooparticlesapi.mixin.events.entity.living;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.FabricEffectCure;
import cn.coostack.cooparticlesapi.event.events.entity.living.MobEffectRemoveEvent;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import java.util.Iterator;
import cn.coostack.cooparticlesapi.event.events.entity.living.MobEffectApplyEvent;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import cn.coostack.cooparticlesapi.event.events.entity.living.MobEffectAddingEvent;
import cn.coostack.cooparticlesapi.event.events.entity.living.MobEffectExpiredEvent;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 保留原有添加、更新、移除后的通知。 */
@Mixin(LivingEntity.class)
abstract class MobEffectsMixin {
    @WrapOperation(method = "checkTotemDeathProtection", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;removeAllEffects()Z"))
    private boolean totem(LivingEntity living, Operation<Boolean> original) {
        return FabricEffectCure.withSource("protected_by_totem", () -> original.call(living));
    }

    @Inject(method = "removeEffect(Lnet/minecraft/core/Holder;)Z", at = @At("HEAD"), cancellable = true)
    private void removeSingle(Holder<MobEffect> effect, CallbackInfoReturnable<Boolean> cir) {
        String source = FabricEffectCure.consume();
        LivingEntity living = (LivingEntity) (Object) this;
        MobEffectInstance instance = living.getEffect(effect);
        if (source != null && instance == null) return;
        if (CooEventBus.call(new MobEffectRemoveEvent(living, effect, source, instance)).isCancelled()) cir.setReturnValue(false);
    }

    @Inject(method = "removeAllEffects()Z", at = @At("HEAD"))
    private void startClear(CallbackInfoReturnable<Boolean> cir, @Share("cure") LocalRef<String> cure) {
        cure.set(FabricEffectCure.consume());
    }

    @WrapOperation(method = "removeAllEffects()Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;onEffectRemoved(Lnet/minecraft/world/effect/MobEffectInstance;)V"))
    private void clearItem(LivingEntity living, MobEffectInstance effect, Operation<Void> original,
                           @Share("cure") LocalRef<String> cure, @Share("skip") LocalBooleanRef skip) {
        skip.set(CooEventBus.call(new MobEffectRemoveEvent(living, effect.getEffect(), cure.get(), effect)).isCancelled());
        if (!skip.get()) original.call(living, effect);
    }

    @WrapOperation(method = "removeAllEffects()Z", at = @At(value = "INVOKE", target = "Ljava/util/Iterator;remove()V"))
    private void removeItem(Iterator<?> iterator, Operation<Void> original, @Share("skip") LocalBooleanRef skip) {
        if (!skip.get()) original.call(iterator);
    }

    @WrapOperation(method = {"addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z", "forceAddEffect"}, require = 2,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;canBeAffected(Lnet/minecraft/world/effect/MobEffectInstance;)Z"))
    private boolean applicable(LivingEntity living, MobEffectInstance effect, Operation<Boolean> original,
                               @Local(argsOnly = true) Entity source) {
        Boolean result = CooEventBus.call(new MobEffectApplyEvent(living, effect, source)).getResult();
        return result != null ? result : original.call(living, effect);
    }
    @Inject(method = "addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z",
            at = @At(value = "INVOKE", target = "Ljava/util/Map;get(Ljava/lang/Object;)Ljava/lang/Object;", shift = At.Shift.AFTER))
    private void beforeMerge(MobEffectInstance effect, Entity source, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity living = (LivingEntity) (Object) this;
        CooEventBus.call(new MobEffectAddingEvent(living, living.getEffect(effect.getEffect()), effect, source));
    }

    @ModifyExpressionValue(method = "tickEffects()V", at = @At(value = "FIELD", target = "Lnet/minecraft/world/level/Level;isClientSide:Z", ordinal = 0))
    private boolean retainExpired(boolean client, @Local MobEffectInstance effect) {
        return client || CooEventBus.call(new MobEffectExpiredEvent((LivingEntity) (Object) this, effect)).isCancelled();
    }
}
