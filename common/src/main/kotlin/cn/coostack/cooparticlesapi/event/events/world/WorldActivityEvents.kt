package cn.coostack.cooparticlesapi.event.events.world

import cn.coostack.cooparticlesapi.event.api.CooEvent
import cn.coostack.cooparticlesapi.event.api.EventCancelable
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.MobCategory
import net.minecraft.core.BlockPos
import net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData
import net.minecraft.world.entity.ai.village.VillageSiege
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.CustomSpawner
import net.minecraft.world.level.Explosion
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3

/** 本次候选表的可写副本，取消后返回空表。 */
class PotentialSpawnsEvent(
    val world: ServerLevel, val category: MobCategory, val pos: BlockPos, val candidates: MutableList<SpawnerData>
) : CooEvent(), EventCancelable {
    override var isCancelled = false
}

/** 单个实体受爆炸影响时的速度增量，修改值也用于玩家同步。 */
class ExplosionKnockbackEvent(world: Level, explosion: Explosion, val affectedEntity: Entity, var knockbackVelocity: Vec3) :
    ExplosionEvent(world, explosion) {
    val affectedBlocks get() = explosion.toBlow
}

/** 围城已经选定候选点，取消本次围城准备。 */
class VillageSiegeEvent(val siege: VillageSiege, val world: Level, val player: Player, val attemptedSpawnPos: Vec3) :
    CooEvent(), EventCancelable {
    override var isCancelled = false
}

/** 服务器世界构造末尾可增删本世界的独立生成器。 */
class ModifyCustomSpawnersEvent(val world: ServerLevel, val customSpawners: MutableList<CustomSpawner>) : CooEvent()
