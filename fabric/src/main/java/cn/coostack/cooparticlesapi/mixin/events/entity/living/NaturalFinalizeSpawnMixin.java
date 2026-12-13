package cn.coostack.cooparticlesapi.mixin.events.entity.living;

import cn.coostack.cooparticlesapi.FabricSpawnInitialization;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.ServerLevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** 自然生成和区块生成在调用子类初始化前只派发一次。 */
@Mixin(NaturalSpawner.class)
abstract class NaturalFinalizeSpawnMixin {
    /** @return 初始化结果；跳过时与原生平台一致返回空值。 */
    @WrapOperation(method = {"spawnCategoryForPosition", "spawnMobsForChunkGeneration"}, require = 2,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;finalizeSpawn(Lnet/minecraft/world/level/ServerLevelAccessor;Lnet/minecraft/world/DifficultyInstance;Lnet/minecraft/world/entity/MobSpawnType;Lnet/minecraft/world/entity/SpawnGroupData;)Lnet/minecraft/world/entity/SpawnGroupData;"))
    private static SpawnGroupData initialize(Mob mob, ServerLevelAccessor level, DifficultyInstance difficulty,
            MobSpawnType reason, SpawnGroupData data, Operation<SpawnGroupData> original, @Share("denySpawn") LocalBooleanRef deny) {
        return FabricSpawnInitialization.initialize(mob, level, difficulty, reason, data, original, deny);
    }

    @WrapOperation(method = "spawnCategoryForPosition", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerLevel;addFreshEntityWithPassengers(Lnet/minecraft/world/entity/Entity;)V"))
    private static void natural(ServerLevel level, Entity entity, Operation<Void> original, @Share("denySpawn") LocalBooleanRef deny) {
        if (!deny.get()) original.call(level, entity);
    }

    @WrapOperation(method = "spawnMobsForChunkGeneration", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/ServerLevelAccessor;addFreshEntityWithPassengers(Lnet/minecraft/world/entity/Entity;)V"))
    private static void generation(ServerLevelAccessor level, Entity entity, Operation<Void> original, @Share("denySpawn") LocalBooleanRef deny) {
        if (!deny.get()) original.call(level, entity);
    }
}
