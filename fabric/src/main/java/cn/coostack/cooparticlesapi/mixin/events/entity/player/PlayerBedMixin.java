package cn.coostack.cooparticlesapi.mixin.events.entity.player;

import cn.coostack.cooparticlesapi.listener.SleepDecisions;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Player.BedSleepingProblem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** 原版在睡眠期间检查白天；改写判定而不直接调用唤醒方法。 */
@Mixin(Player.class)
abstract class PlayerBedMixin {
    @ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;isDay()Z"))
    private boolean shouldWake(boolean day) {
        return !SleepDecisions.keep((Player) (Object) this, day ? BedSleepingProblem.NOT_POSSIBLE_NOW : null, !day);
    }
}
