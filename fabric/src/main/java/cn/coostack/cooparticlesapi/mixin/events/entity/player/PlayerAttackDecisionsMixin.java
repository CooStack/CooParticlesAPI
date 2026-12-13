package cn.coostack.cooparticlesapi.mixin.events.entity.player;

import cn.coostack.cooparticlesapi.event.events.entity.player.CriticalHitEvent;
import cn.coostack.cooparticlesapi.event.events.entity.player.SweepAttackEvent;
import cn.coostack.cooparticlesapi.listener.PlayerAttackDecisions;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** 1.21.1 的局部变量 9 为暴击判定，11 为横扫判定。只改写对应读取位置。 */
@Mixin(Player.class)
abstract class PlayerAttackDecisionsMixin {
    @ModifyVariable(method = "attack", at = @At("STORE"), index = 9)
    private boolean critical(boolean vanilla, Entity target, @Share("critical") LocalRef<CriticalHitEvent> ref) {
        var event = new CriticalHitEvent((Player) (Object) this, target, vanilla, vanilla ? 1.5F : 1F);
        ref.set(PlayerAttackDecisions.critical(event));
        return event.isCriticalHit();
    }

    @ModifyConstant(method = "attack", constant = @Constant(floatValue = 1.5F))
    private float multiplier(float vanilla, @Share("critical") LocalRef<CriticalHitEvent> ref) {
        return ref.get().getDamageMultiplier();
    }

    @ModifyVariable(method = "attack", at = @At(value = "LOAD", ordinal = 1), index = 9)
    private boolean preventsSweep(boolean critical, @Share("critical") LocalRef<CriticalHitEvent> ref) {
        return critical && ref.get().getDisableSweep();
    }

    @ModifyVariable(method = "attack", at = @At(value = "LOAD", ordinal = 0), index = 11)
    private boolean sweep(boolean vanilla, Entity target) {
        return PlayerAttackDecisions.sweep(new SweepAttackEvent((Player) (Object) this, target, vanilla)).isSweeping();
    }
}
