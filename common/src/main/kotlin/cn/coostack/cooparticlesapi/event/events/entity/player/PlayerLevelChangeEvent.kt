package cn.coostack.cooparticlesapi.event.events.entity.player

import cn.coostack.cooparticlesapi.event.api.EventCancelable
import net.minecraft.world.entity.player.Player

/** 经验等级增减前；levels 为有符号等级增量，取消只影响本次等级变化。 */
class PlayerLevelChangeEvent(player: Player, var levels: Int) : PlayerEvent(player), EventCancelable {
    override var isCancelled: Boolean = false
}
