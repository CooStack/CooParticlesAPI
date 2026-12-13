package cn.coostack.cooparticlesapi.event.events.world

import cn.coostack.cooparticlesapi.event.api.CooEvent
import cn.coostack.cooparticlesapi.event.api.EventCancelable
import net.minecraft.core.BlockPos
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.Explosion
import net.minecraft.world.level.Level

/** [world] 中 [explosion] 的同步计算阶段，监听器只应在当前逻辑侧使用。 */
abstract class ExplosionEvent(val world: Level, val explosion: Explosion) : CooEvent()

/** [world] 构造 [explosion] 后、计算影响范围前触发。 */
class ExplosionStartEvent(world: Level, explosion: Explosion) : ExplosionEvent(world, explosion), EventCancelable {
    /** 是否跳过爆炸计算和结算，不撤销已执行的引爆源逻辑。 */
    override var isCancelled = false
}

/**
 * [world] 中的 [explosion] 已完成候选收集，尚未结算伤害。
 * [affectedEntities] 和 [affectedBlocks] 都是原始可变列表，仅可在当前回调中调整。
 */
class ExplosionDetonateEvent(
    world: Level,
    explosion: Explosion,
    val affectedEntities: MutableList<Entity>,
    val affectedBlocks: MutableList<BlockPos>
) : ExplosionEvent(world, explosion)
