package cn.coostack.cooparticlesapi.event.events.entity.player

import cn.coostack.cooparticlesapi.event.api.EventCancelable
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.block.state.BlockState

/** 计算破坏速度时，originalSpeed 为调整前速度，取消时不能继续破坏。 */
class PlayerBreakSpeedEvent(player: Player, val state: BlockState, val originalSpeed: Float) : PlayerEvent(player), EventCancelable {
    /** 本次计算使用的最终破坏速度。 */
    var newSpeed: Float = originalSpeed

    override var isCancelled: Boolean = false
}
