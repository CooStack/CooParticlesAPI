package cn.coostack.cooparticlesapi.event.events.block

import cn.coostack.cooparticlesapi.event.api.CooEvent
import cn.coostack.cooparticlesapi.event.api.EventCancelable
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.Level

/** 同步方块操作的公共上下文；[world] 是触发侧世界，[pos] 为操作位置。 */
abstract class BlockEvent(val world: Level, val pos: BlockPos) : CooEvent()

/** [world] 中 [pos] 的活塞动作；[direction] 为活塞朝向，[extending] 为真表示伸出，否则为收回。 */
abstract class PistonEvent(world: Level, pos: BlockPos, val direction: Direction, val extending: Boolean) :
    BlockEvent(world, pos)

/** [world] 中 [pos] 的活塞准备沿 [direction] 执行 [extending] 指示的动作，动作仍可能失败。 */
class PistonPreEvent(world: Level, pos: BlockPos, direction: Direction, extending: Boolean) :
    PistonEvent(world, pos, direction, extending), EventCancelable {
    /** 是否阻止本次活塞动作。 */
    override var isCancelled = false
}

/** [world] 中 [pos] 的活塞已按 [direction] 和 [extending] 完成方块事件处理，不代表动画结束。 */
class PistonPostEvent(world: Level, pos: BlockPos, direction: Direction, extending: Boolean) :
    PistonEvent(world, pos, direction, extending)

/** [entity] 从 [fallDistance] 格高处落到 [world] 中的 [pos]，即将使耕地变成泥土。 */
class FarmlandTrampleEvent(world: Level, pos: BlockPos, val entity: Entity, val fallDistance: Float) :
    BlockEvent(world, pos), EventCancelable {
    /** 是否阻止耕地退化，不影响摔落伤害。 */
    override var isCancelled = false
}

/** [world] 中 [pos] 将通知 [notifiedSides] 所列邻居；[forceRedstoneUpdate] 表示强制红石更新。 */
class NeighborNotifyEvent(world: Level, pos: BlockPos, val notifiedSides: Set<Direction>, val forceRedstoneUpdate: Boolean) :
    BlockEvent(world, pos), EventCancelable {
    /** 请求跳过通知；NeoForge 21.1.200 的全方向通知原生路径忽略取消结果。 */
    override var isCancelled = false
}
