package cn.coostack.cooparticlesapi.mixin.events.entity.living;

import cn.coostack.cooparticlesapi.listener.FabricAirEvents;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
abstract class LivingAirMixin {
    @Shadow protected abstract int decreaseAirSupply(int air);
    @Shadow protected abstract int increaseAirSupply(int air);

    @ModifyExpressionValue(method = "baseTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;canBreatheUnderwater()Z"))
    private boolean underwaterBreathing(boolean innate) {
        LivingEntity living = (LivingEntity) (Object) this;
        boolean protectedBreath = innate || MobEffectUtil.hasWaterBreathing(living)
                || living instanceof Player player && player.getAbilities().invulnerable;
        updateBreathing(living, protectedBreath, protectedBreath);
        // 跳过原版重复扣气，保留后续水下离乘逻辑。
        return true;
    }

    @ModifyExpressionValue(method = "baseTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getMaxAirSupply()I"))
    private int surfaceBreathing(int maximum) {
        updateBreathing((LivingEntity) (Object) this, true, false);
        // 原版在空气值小于上限时补气，此处已完成结算。
        return Integer.MIN_VALUE;
    }

    @Unique
    private void updateBreathing(LivingEntity living, boolean canBreathe, boolean suppressRefill) {
        int before = living.getAirSupply();
        int cost = before - decreaseAirSupply(before);
        int refill = increaseAirSupply(before) - before;
        var breath = FabricAirEvents.breathe(living, canBreathe, cost, suppressRefill ? 0 : refill);
        int current = living.getAirSupply();
        living.setAirSupply(breath.getCanBreathe()
                ? Math.min(current + breath.getRefillAirAmount(), living.getMaxAirSupply())
                : current - breath.getConsumeAirAmount());
        if (living.getAirSupply() > 0) return;
        var drown = FabricAirEvents.drown(living, living.getAirSupply());
        if (drown.isCancelled() || !drown.isDrowning()) return;
        living.setAirSupply(0);
        var movement = living.getDeltaMovement();
        var random = living.getRandom();
        for (int i = 0; i < drown.getBubbleCount(); i++) {
            living.level().addParticle(ParticleTypes.BUBBLE,
                    living.getX() + (random.nextDouble() - random.nextDouble()),
                    living.getY() + (random.nextDouble() - random.nextDouble()),
                    living.getZ() + (random.nextDouble() - random.nextDouble()),
                    movement.x, movement.y, movement.z);
        }
        if (drown.getDamageAmount() > 0) living.hurt(living.damageSources().drown(), drown.getDamageAmount());
    }
}
