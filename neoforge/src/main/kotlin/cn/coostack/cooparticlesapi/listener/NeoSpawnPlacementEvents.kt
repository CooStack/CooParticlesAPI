package cn.coostack.cooparticlesapi.listener

import cn.coostack.cooparticlesapi.CooParticlesConstants
import cn.coostack.cooparticlesapi.event.CooEventBus
import cn.coostack.cooparticlesapi.event.events.entity.living.MobDespawnEvent
import cn.coostack.cooparticlesapi.event.events.entity.living.SpawnClusterSizeEvent
import cn.coostack.cooparticlesapi.event.events.entity.living.MobSplitEvent
import net.neoforged.neoforge.event.entity.living.MobSplitEvent as NativeSplit
import net.neoforged.neoforge.event.entity.living.MobDespawnEvent as NativeDespawn
import net.neoforged.neoforge.event.entity.living.SpawnClusterSizeEvent as NativeCluster
import cn.coostack.cooparticlesapi.event.events.entity.living.MobFinalizeSpawnEvent
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent
import cn.coostack.cooparticlesapi.event.events.entity.living.SpawnPlacementCheckEvent
import cn.coostack.cooparticlesapi.event.events.entity.living.SpawnPositionCheckEvent
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent.PositionCheck
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent.SpawnPlacementCheck
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent.SpawnPlacementCheck.Result

@EventBusSubscriber(modid = CooParticlesConstants.MOD_ID)
object NeoSpawnPlacementEvents {
    @JvmStatic @SubscribeEvent
    fun split(event: NativeSplit) {
        if (CooEventBus.call(MobSplitEvent(event.parent, event.children)).isCancelled) event.isCanceled = true
    }

    @JvmStatic @SubscribeEvent
    fun despawn(event: NativeDespawn) {
        val check = MobDespawnEvent(event.entity)
        check.result = when (event.result) {
            NativeDespawn.Result.ALLOW -> true
            NativeDespawn.Result.DENY -> false
            NativeDespawn.Result.DEFAULT -> null
        }
        event.result = when (CooEventBus.call(check).result) {
            true -> NativeDespawn.Result.ALLOW
            false -> NativeDespawn.Result.DENY
            null -> NativeDespawn.Result.DEFAULT
        }
    }

    @JvmStatic @SubscribeEvent
    fun cluster(event: NativeCluster) {
        event.size = CooEventBus.call(SpawnClusterSizeEvent(event.entity, event.size)).size
    }

    /** 两个取消标志分别控制初始化和入世。 */
    @JvmStatic @SubscribeEvent
    fun finalizeMob(event: FinalizeSpawnEvent) {
        val check = MobFinalizeSpawnEvent(event.entity, event.spawnType, event.level, event.difficulty, event.spawnData)
        check.isSpawnCancelled = event.isSpawnCancelled
        check.isCancelled = event.isCanceled
        CooEventBus.call(check)
        event.difficulty = check.difficulty ?: event.difficulty
        event.spawnData = check.spawnData
        event.isCanceled = check.isCancelled
        if (event.isSpawnCancelled != check.isSpawnCancelled) event.isSpawnCancelled = check.isSpawnCancelled
    }

    /** 保留先前原生监听器给出的三态结果。 */
    @JvmStatic @SubscribeEvent
    fun position(event: PositionCheck) {
        val current = when (event.result) {
            PositionCheck.Result.SUCCEED -> true
            PositionCheck.Result.FAIL -> false
            PositionCheck.Result.DEFAULT -> null
        }
        val check = SpawnPositionCheckEvent(event.entity, event.level, event.spawnType, event.spawner, current)
        event.result = when (CooEventBus.call(check).result) {
            true -> PositionCheck.Result.SUCCEED
            false -> PositionCheck.Result.FAIL
            null -> PositionCheck.Result.DEFAULT
        }
    }

    @JvmStatic @SubscribeEvent
    fun check(event: SpawnPlacementCheck) {
        val current = when (event.result) {
            Result.SUCCEED -> true
            Result.FAIL -> false
            Result.DEFAULT -> null
        }
        val check = SpawnPlacementCheckEvent(
            event.entityType, event.level, event.spawnType, event.pos, event.random, event.defaultResult, current
        )
        event.result = when (CooEventBus.call(check).result) {
            true -> Result.SUCCEED
            false -> Result.FAIL
            null -> Result.DEFAULT
        }
    }
}
