package cn.coostack.cooparticlesapi.event.events.entity.player

import cn.coostack.cooparticlesapi.event.api.EventCancelable
import net.minecraft.world.entity.player.Player

/** 经验点增减前；amount 为有符号增量，取消本次变化将保留原值。 */
class PlayerXpChangeEvent(player: Player, var amount: Int) : PlayerEvent(player), EventCancelable {
    override var isCancelled: Boolean = false
}
