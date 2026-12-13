package cn.coostack.cooparticlesapi.mixin.events.entity.living;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.entity.living.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 在生物基础方法上分发生命、运动、装备和状态效果事件。 */
@Mixin(LivingEntity.class)
abstract class LivingActionsMixin {
    @Unique
    private LivingEntity cooLivingSubject() {
        return (LivingEntity) (Object) this;
    }

    @Inject(method = "hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z", at = @At("HEAD"), cancellable = true)
    private void onIncoming(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity living = cooLivingSubject();
        if (!living.level().isClientSide && CooEventBus.call(new LivingIncomingDamageEvent(living, source, amount)).isCancelled()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "heal(F)V", at = @At("HEAD"), cancellable = true)
    private void onHeal(float amount, CallbackInfo ci) {
        if (CooEventBus.call(new LivingHealEvent(cooLivingSubject(), amount)).isCancelled()) ci.cancel();
    }

    @Inject(method = "knockback(DDD)V", at = @At("HEAD"), cancellable = true)
    private void onKnockback(double strength, double x, double z, CallbackInfo ci) {
        if (CooEventBus.call(new LivingKnockBackEvent(cooLivingSubject(), strength, x, z)).isCancelled()) ci.cancel();
    }

    @Inject(method = "causeFallDamage(FFLnet/minecraft/world/damagesource/DamageSource;)Z", at = @At("HEAD"), cancellable = true)
    private void onFall(float distance, float multiplier, DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        if (CooEventBus.call(new LivingFallEvent(cooLivingSubject(), distance, multiplier, source)).isCancelled()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "jumpFromGround()V", at = @At("TAIL"))
    private void onJump(CallbackInfo ci) {
        CooEventBus.call(new LivingJumpEvent(cooLivingSubject()));
    }

    @Inject(method = "startSleeping(Lnet/minecraft/core/BlockPos;)V", at = @At("TAIL"))
    private void onSleep(BlockPos pos, CallbackInfo ci) {
        CooEventBus.call(new LivingSleepEvent(cooLivingSubject(), pos));
    }

    @Inject(method = "stopSleeping()V", at = @At("HEAD"))
    private void onWake(CallbackInfo ci) {
        LivingEntity living = cooLivingSubject();
        living.getSleepingPos().ifPresent(pos -> CooEventBus.call(new LivingWakeUpEvent(living, pos)));
    }

    @Inject(method = "onEquipItem(Lnet/minecraft/world/entity/EquipmentSlot;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)V", at = @At("HEAD"))
    private void onEquip(EquipmentSlot slot, ItemStack previous, ItemStack current, CallbackInfo ci) {
        if (!ItemStack.matches(previous, current)) {
            CooEventBus.call(new LivingEquipmentChangeEvent(cooLivingSubject(), slot, previous.copy(), current.copy()));
        }
    }

    @Inject(method = "addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z", at = @At("HEAD"), cancellable = true)
    private void beforeEffect(MobEffectInstance effect, Entity source, CallbackInfoReturnable<Boolean> cir) {
        if (CooEventBus.call(new MobEffectApplyEvent(cooLivingSubject(), effect, source)).isCancelled()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "onEffectAdded(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)V", at = @At("TAIL"))
    private void onAdded(MobEffectInstance effect, Entity source, CallbackInfo ci) {
        CooEventBus.call(new MobEffectAddedEvent(cooLivingSubject(), effect, source));
    }

    @Inject(method = "onEffectUpdated(Lnet/minecraft/world/effect/MobEffectInstance;ZLnet/minecraft/world/entity/Entity;)V", at = @At("TAIL"))
    private void onUpdated(MobEffectInstance effect, boolean reapply, Entity source, CallbackInfo ci) {
        CooEventBus.call(new MobEffectUpdatedEvent(cooLivingSubject(), effect, reapply, source));
    }

    @Inject(method = "removeEffect(Lnet/minecraft/core/Holder;)Z", at = @At("HEAD"), cancellable = true)
    private void beforeRemoval(Holder<MobEffect> effect, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity living = cooLivingSubject();
        if (living.hasEffect(effect) && CooEventBus.call(new MobEffectRemoveEvent(living, effect)).isCancelled()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "onEffectRemoved(Lnet/minecraft/world/effect/MobEffectInstance;)V", at = @At("TAIL"))
    private void onRemoved(MobEffectInstance effect, CallbackInfo ci) {
        CooEventBus.call(new MobEffectRemovedEvent(cooLivingSubject(), effect));
    }
}
