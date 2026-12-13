package cn.coostack.cooparticlesapi.mixin.events.entity.living;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.entity.living.EntityMobGriefingEvent;
import cn.coostack.cooparticlesapi.event.events.entity.living.LivingDestroyBlockEvent;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(WitherBoss.class)
abstract class WitherDestroyMixin {
    @ModifyExpressionValue(method = "customServerAiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/GameRules;getBoolean(Lnet/minecraft/world/level/GameRules$Key;)Z", ordinal = 0))
    private boolean checkWitherGriefing(boolean original) {
        return CooEventBus.call(new EntityMobGriefingEvent((WitherBoss) (Object) this, original, original)).getCanGrief();
    }

    @ModifyExpressionValue(method = "customServerAiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/boss/wither/WitherBoss;canDestroy(Lnet/minecraft/world/level/block/state/BlockState;)Z"))
    private boolean allowDestruction(boolean allowed, @Local(index = 5) BlockPos pos, @Local(index = 6) BlockState state) {
        return allowed && !CooEventBus.call(new LivingDestroyBlockEvent((WitherBoss) (Object) this, pos.immutable(), state)).isCancelled();
    }
}
