package cn.coostack.cooparticlesapi.event.events.entity.player

import cn.coostack.cooparticlesapi.event.api.EventCancelable
import net.minecraft.world.entity.ExperienceOrb
import net.minecraft.world.entity.player.Player

/** 服务端拾取经验球前，取消后保留经验球。 */
class PlayerPickupXpEvent(player: Player, val orb: ExperienceOrb) : PlayerEvent(player), EventCancelable {
    override var isCancelled: Boolean = false
}
