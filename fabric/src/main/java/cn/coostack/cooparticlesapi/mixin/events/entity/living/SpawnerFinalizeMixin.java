package cn.coostack.cooparticlesapi.mixin.events.entity.living;

import cn.coostack.cooparticlesapi.FabricSpawnInitialization;
import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.entity.living.MobFinalizeSpawnEvent;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.ServerLevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 普通刷怪笼按候选记录初始化和入世决定，不跨游戏刻保存。 */
@Mixin(BaseSpawner.class)
abstract class SpawnerFinalizeMixin {
    /** @return 原版初始化结果，刷怪笼不在候选间传递组数据。 */
    @WrapOperation(method = "serverTick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;finalizeSpawn(Lnet/minecraft/world/level/ServerLevelAccessor;Lnet/minecraft/world/DifficultyInstance;Lnet/minecraft/world/entity/MobSpawnType;Lnet/minecraft/world/entity/SpawnGroupData;)Lnet/minecraft/world/entity/SpawnGroupData;"))
    private SpawnGroupData initializeSpawner(Mob mob, ServerLevelAccessor level, DifficultyInstance difficulty,
            MobSpawnType reason, SpawnGroupData data, Operation<SpawnGroupData> original,
            @Share("checked") LocalBooleanRef checked, @Share("denySpawn") LocalBooleanRef deny) {
        checked.set(true);
        return FabricSpawnInitialization.initialize(mob, level, difficulty, reason, data, original, deny);
    }

    /** 自定义数据跳过原版初始化，仍可禁止入世。 */
    @Inject(method = "serverTick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/SpawnData;getEquipment()Ljava/util/Optional;"))
    private void beforeEquipment(ServerLevel level, BlockPos pos, CallbackInfo ci, @Local Mob mob,
            @Share("checked") LocalBooleanRef checked, @Share("denySpawn") LocalBooleanRef deny) {
        if (!checked.get()) {
            FabricSpawnInitialization.customSpawner(mob, level, level.getCurrentDifficultyAt(mob.blockPosition()), deny);
        }
        checked.set(false);
    }

    /** @return 拒绝时沿用原版入世失败分支，否则返回原始结果。 */
    @WrapOperation(method = "serverTick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;tryAddFreshEntityWithPassengers(Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean addCandidate(ServerLevel level, Entity entity, Operation<Boolean> original, @Share("denySpawn") LocalBooleanRef deny) {
        boolean blocked = deny.get();
        deny.set(false);
        return !blocked && original.call(level, entity);
    }
}
