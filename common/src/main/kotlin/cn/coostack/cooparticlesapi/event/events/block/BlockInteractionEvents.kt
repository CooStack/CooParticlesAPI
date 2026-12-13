package cn.coostack.cooparticlesapi.event.events.block

import cn.coostack.cooparticlesapi.event.api.CooEvent
import cn.coostack.cooparticlesapi.event.api.EventCancelable
import net.minecraft.core.BlockPos
import net.minecraft.core.Holder
import net.minecraft.util.RandomSource
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument
import net.minecraft.world.level.portal.PortalShape

/** 树苗与菌类实际生成前的特征选择，取消会中止整次尝试。 */
class BlockGrowFeatureEvent(
    val world: LevelAccessor, val random: RandomSource, val pos: BlockPos, var feature: Holder<ConfiguredFeature<*, *>>?
) : CooEvent(), EventCancelable {
    override var isCancelled = false
}

/** 音符编号为原版从低到高的 0 到 24，播放阶段的修改不写回世界。 */
abstract class NoteBlockEvent(world: Level, pos: BlockPos, val state: BlockState, note: Int) :
    BlockEvent(world, pos), EventCancelable {
    override var isCancelled = false
    var noteId = note
        set(value) {
            require(value in 0..24)
            field = value
        }

    /** 调音前保留原编号，取消时终止交互。 */
    class Change(world: Level, pos: BlockPos, state: BlockState, val oldNoteId: Int, note: Int) :
        NoteBlockEvent(world, pos, state, note)

    /** 本次演奏使用的音色和音高。 */
    class Play(world: Level, pos: BlockPos, state: BlockState, note: Int, var instrument: NoteBlockInstrument) :
        NoteBlockEvent(world, pos, state, note)
}

/** 在有效框架内点火时触发，取消后继续普通火焰逻辑。 */
class PortalSpawnEvent(world: Level, pos: BlockPos, val state: BlockState, val portalSize: PortalShape) :
    BlockEvent(world, pos), EventCancelable {
    override var isCancelled = false
}

/** 流体准备在目标位置生成方块，液体来源和目标可以重合。 */
class FluidPlaceBlockEvent(
    val world: LevelAccessor, val pos: BlockPos, val liquidPos: BlockPos,
    val originalState: BlockState, var newState: BlockState
) : CooEvent(), EventCancelable {
    override var isCancelled = false
    val resultingState get() = if (isCancelled) originalState else newState
}

/** 当前相邻源方块能否计入新源的数量，仍需满足底部支撑条件。 */
class CreateFluidSourceEvent(world: Level, pos: BlockPos, val state: BlockState, val vanillaResult: Boolean) :
    BlockEvent(world, pos) {
    var canConvert = vanillaResult
}

/** 随机刻作物生长，前置判定可覆盖随机结果，后置提供变化前后状态。 */
abstract class CropGrowEvent(world: Level, pos: BlockPos, val state: BlockState) : BlockEvent(world, pos) {
    /** 空值保留原版随机结果。 */
    class Pre(world: Level, pos: BlockPos, state: BlockState) : CropGrowEvent(world, pos, state) {
        var result: Boolean? = null
    }

    /** [originalState] 为写入前的作物状态。 */
    class Post(world: Level, pos: BlockPos, val originalState: BlockState, state: BlockState) :
        CropGrowEvent(world, pos, state)
}
