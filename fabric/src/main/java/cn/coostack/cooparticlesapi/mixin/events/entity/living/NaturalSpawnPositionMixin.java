package cn.coostack.cooparticlesapi.mixin.events.entity.living;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.entity.living.SpawnClusterSizeEvent;
import cn.coostack.cooparticlesapi.event.events.entity.living.SpawnPositionCheckEvent;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.ServerLevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** 距离筛选之后检查自然生成及区块生成，每个候选独立决定是否跳过阻挡检查。 */
@Mixin(NaturalSpawner.class)
abstract class NaturalSpawnPositionMixin {
    /** 只接管自然生成读取上限的位置，不改变其他调用者读取的默认值。 */
    @WrapOperation(method = "spawnCategoryForPosition", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Mob;getMaxSpawnClusterSize()I"))
    private static int cluster(Mob mob, Operation<Integer> original) {
        return CooEventBus.call(new SpawnClusterSizeEvent(mob, original.call(mob))).getSize();
    }

    /** @return 原版规则结果或监听器的覆盖值。 */
    @WrapOperation(method = {"isValidPositionForMob", "spawnMobsForChunkGeneration"}, require = 2,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;checkSpawnRules(Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/world/entity/MobSpawnType;)Z"))
    private static boolean rules(Mob mob, LevelAccessor level, MobSpawnType reason, Operation<Boolean> original,
                                 @Share("positionAllowed") LocalBooleanRef allowed) {
        Boolean result = CooEventBus.call(new SpawnPositionCheckEvent(mob, (ServerLevelAccessor) level, reason, null, null)).getResult();
        allowed.set(Boolean.TRUE.equals(result));
        return result != null ? result : original.call(mob, level, reason);
    }

    /** @return 强制通过时不再运行阻挡检查。 */
    @WrapOperation(method = {"isValidPositionForMob", "spawnMobsForChunkGeneration"}, require = 2,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;checkSpawnObstruction(Lnet/minecraft/world/level/LevelReader;)Z"))
    private static boolean obstruction(Mob mob, LevelReader level, Operation<Boolean> original,
                                       @Share("positionAllowed") LocalBooleanRef allowed) {
        return allowed.get() || original.call(mob, level);
    }
}
