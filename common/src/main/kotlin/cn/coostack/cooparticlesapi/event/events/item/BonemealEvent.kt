package cn.coostack.cooparticlesapi.event.events.item

import cn.coostack.cooparticlesapi.event.api.CooEvent
import cn.coostack.cooparticlesapi.event.api.EventCancelable
import net.minecraft.core.BlockPos
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.BonemealableBlock
import net.minecraft.world.level.block.state.BlockState

/** 玩家或发射器尝试施肥。写入成功与否后跳过原版作物处理。 */
class BonemealEvent(
    val player: Player?, val level: Level, val pos: BlockPos, val state: BlockState, val stack: ItemStack
) : CooEvent(), EventCancelable {
    override var isCancelled = false
    var isSuccessful = false
        set(value) {
            field = value
            isCancelled = true
        }
    val isValidBonemealTarget: Boolean
        get() = (state.block as? BonemealableBlock)?.isValidBonemealTarget(level, pos, state) == true
}
