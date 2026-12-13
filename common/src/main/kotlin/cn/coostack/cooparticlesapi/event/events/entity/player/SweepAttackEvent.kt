package cn.coostack.cooparticlesapi.event.events.entity.player

import cn.coostack.cooparticlesapi.event.api.EventCancelable
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player

/** 以 isSweeping 决定是否横扫；取消只阻止后续原生监听，不重置横扫判定。 */
class SweepAttackEvent(player: Player, val target: Entity, val isVanillaSweep: Boolean) : PlayerEvent(player), EventCancelable {
    var isSweeping = isVanillaSweep
    override var isCancelled = false
}
