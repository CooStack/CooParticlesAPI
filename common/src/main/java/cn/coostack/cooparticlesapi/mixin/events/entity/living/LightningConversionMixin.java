package cn.coostack.cooparticlesapi.mixin.events.entity.living;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.entity.living.LivingConversionPreEvent;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.npc.Villager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** 两条雷击路径直接创建目标，均不经过 Mob.convertTo。 */
@Mixin({Pig.class, Villager.class})
abstract class LightningConversionMixin {
    /** 只影响本次难度比较，使取消沿用原版普通雷击分支。 */
    @ModifyExpressionValue(method = "thunderHit(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LightningBolt;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;getDifficulty()Lnet/minecraft/world/Difficulty;"))
    private Difficulty conversionDifficulty(Difficulty difficulty) {
        if (difficulty == Difficulty.PEACEFUL) return difficulty;
        Mob mob = (Mob) (Object) this;
        EntityType<?> type = mob instanceof Pig ? EntityType.ZOMBIFIED_PIGLIN : EntityType.WITCH;
        return CooEventBus.call(new LivingConversionPreEvent(mob, type, false)).isCancelled() ? Difficulty.PEACEFUL : difficulty;
    }

}
