package cn.coostack.cooparticlesapi.event.events.entity.player

import cn.coostack.cooparticlesapi.event.api.EventCancelable
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player

/** 攻击判定前，取消可阻止本次攻击。 */
class PlayerAttackEntityEvent(player: Player, val target: Entity) : PlayerEvent(player), EventCancelable {
    override var isCancelled: Boolean = false
}
