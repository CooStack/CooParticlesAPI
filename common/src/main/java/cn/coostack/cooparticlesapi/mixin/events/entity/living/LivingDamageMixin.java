package cn.coostack.cooparticlesapi.mixin.events.entity.living;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.entity.living.LivingDamagePostEvent;
import cn.coostack.cooparticlesapi.event.events.entity.living.LivingDamagePreEvent;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalFloatRef;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 玩家独立实现实际伤害方法；每次调用独立记录生命值，兼容嵌套伤害。 */
@Mixin({LivingEntity.class, Player.class})
abstract class LivingDamageMixin {
    @Inject(method = "actuallyHurt(Lnet/minecraft/world/damagesource/DamageSource;F)V", at = @At("HEAD"))
    private void beforeDamage(DamageSource source, float amount, CallbackInfo ci, @Share("health") LocalFloatRef health) {
        LivingEntity living = (LivingEntity) (Object) this;
        CooEventBus.call(new LivingDamagePreEvent(living, source, amount));
        health.set(living.getHealth());
    }

    @Inject(method = "actuallyHurt(Lnet/minecraft/world/damagesource/DamageSource;F)V", at = @At("RETURN"))
    private void afterDamage(DamageSource source, float amount, CallbackInfo ci, @Share("health") LocalFloatRef health) {
        LivingEntity living = (LivingEntity) (Object) this;
        CooEventBus.call(new LivingDamagePostEvent(living, source, Math.max(0F, health.get() - living.getHealth())));
    }
}
