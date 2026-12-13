package cn.coostack.cooparticlesapi.mixin.events.entity.living;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.entity.living.SpawnPositionCheckEvent;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** 自定义刷怪规则会跳过生物规则，此时在阻挡检查前补发一次。 */
@Mixin(BaseSpawner.class)
abstract class SpawnerPositionMixin {
    /** @return 拒绝时立即短路，不把候选状态留给下一轮。 */
    @WrapOperation(method = "serverTick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;checkSpawnRules(Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/world/entity/MobSpawnType;)Z"))
    private boolean rules(Mob mob, LevelAccessor level, MobSpawnType reason, Operation<Boolean> original,
                          @Share("positionCheck") LocalRef<SpawnPositionCheckEvent> pending) {
        var event = CooEventBus.call(new SpawnPositionCheckEvent(mob, (ServerLevelAccessor) level, reason, (BaseSpawner) (Object) this, null));
        boolean pass = event.getResult() != null ? event.getResult() : original.call(mob, level, reason);
        pending.set(pass ? event : null);
        return pass;
    }

    /** @return 当前候选的覆盖值或原版阻挡检查结果。 */
    @WrapOperation(method = "serverTick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;checkSpawnObstruction(Lnet/minecraft/world/level/LevelReader;)Z"))
    private boolean obstruction(Mob mob, LevelReader level, Operation<Boolean> original,
                                @Share("positionCheck") LocalRef<SpawnPositionCheckEvent> pending) {
        var event = pending.get();
        pending.set(null);
        if (event == null) event = CooEventBus.call(new SpawnPositionCheckEvent(mob, (ServerLevelAccessor) level,
                MobSpawnType.SPAWNER, (BaseSpawner) (Object) this, null));
        return event.getResult() != null ? event.getResult() : original.call(mob, level);
    }
}
