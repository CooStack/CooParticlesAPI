package cn.coostack.cooparticlesapi.blocks.temp

import net.minecraft.core.BlockPos
import net.minecraft.nbt.CompoundTag
import net.minecraft.resources.ResourceKey
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.state.BlockState
import java.util.UUID

/**
 * 记录单格临时替换所需的信息。原始状态和方块实体数据应在替换前采集。
 *
 * @property effectId 所属临时方块效果实例的标识
 * @property dimension 方块所在的维度
 * @property pos 维度内的绝对世界坐标，应传入不可变的坐标
 * @property originalState 替换前的方块状态
 * @property replacementState 本次替换预期设置的方块状态
 * @property startedAtGameTick 所在维度的绝对起始游戏刻
 * @property expiresAtGameTick 所在维度的绝对到期游戏刻
 * @property originalBlockEntityNbt 替换前的完整方块实体 NBT 快照，无方块实体时为 `null`。持有期间应视为只读。
 */
data class TemporaryBlockRecord(
    val effectId: UUID,
    val dimension: ResourceKey<Level>,
    val pos: BlockPos,
    val originalState: BlockState,
    val replacementState: BlockState,
    val startedAtGameTick: Long,
    val expiresAtGameTick: Long,
    val originalBlockEntityNbt: CompoundTag? = null,
)
