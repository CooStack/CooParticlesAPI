package cn.coostack.cooparticlesapi.mixin.events.world;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.world.ExplosionStartEvent;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 在最内层重载中决定是否执行爆炸，避免重载链重复派发。 */
@Mixin(Level.class)
abstract class LevelExplosionMixin {
    /** 返回已创建的爆炸对象，同时跳过计算和结算。 */
    @Inject(method = "explode(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/damagesource/DamageSource;Lnet/minecraft/world/level/ExplosionDamageCalculator;DDDFZLnet/minecraft/world/level/Level$ExplosionInteraction;ZLnet/minecraft/core/particles/ParticleOptions;Lnet/minecraft/core/particles/ParticleOptions;Lnet/minecraft/core/Holder;)Lnet/minecraft/world/level/Explosion;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Explosion;explode()V"), cancellable = true)
    private void beforeExplosion(CallbackInfoReturnable<Explosion> cir, @Local Explosion explosion) {
        if (CooEventBus.call(new ExplosionStartEvent((Level) (Object) this, explosion)).isCancelled()) {
            cir.setReturnValue(explosion);
        }
    }
}
