package cn.coostack.cooparticlesapi.event.events.entity.living

import cn.coostack.cooparticlesapi.event.api.CooEvent
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.MobSpawnType
import net.minecraft.world.level.BaseSpawner
import net.minecraft.world.level.ServerLevelAccessor

/**
 * [mob] 已定位，在 [level] 中检查生物规则和空间阻挡前同步触发。[spawnType] 为生成原因，
 * [spawner] 仅刷怪笼路径可能提供。[result] 为空沿用原版，真跳过两项检查，假拒绝本次候选。
 * 区块生成时可能不在服务器主线程。不要在监听器内重复执行原版检查。
 */
class SpawnPositionCheckEvent(
    val mob: Mob, val level: ServerLevelAccessor, val spawnType: MobSpawnType,
    val spawner: BaseSpawner?, var result: Boolean? = null
) : CooEvent() {
    /** 触发时的位置快照。 */
    val position = mob.position()
}
