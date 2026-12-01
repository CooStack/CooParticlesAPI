package cn.coostack.cooparticlesapi.blocks.temp

import net.minecraft.core.BlockPos
import net.minecraft.world.level.block.state.BlockState

/**
 * 描述一批临时方块的替换顺序和持续时间。
 *
 * @property positions 按替换顺序排列的绝对世界坐标。调用方应传入独立的列表和不可变的坐标。
 * @property replacementState 应用于这些坐标的临时方块状态
 * @property durationTicks 每格从实际替换起持续的游戏刻数，必须大于零
 * @property stepIntervalTicks 相邻两格开始替换的间隔，单位为游戏刻。为零时在同一刻开始。
 * @throws IllegalArgumentException 持续时间不大于零，或替换间隔为负数时抛出。
 */
data class TemporaryBlockSpec(
    val positions: List<BlockPos>,
    val replacementState: BlockState,
    val durationTicks: Long,
    val stepIntervalTicks: Long,
) {
    init {
        require(durationTicks > 0L) { "Duration must be positive" }
        require(stepIntervalTicks >= 0L) { "Step interval must not be negative" }
    }
}
