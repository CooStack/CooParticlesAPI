package cn.coostack.cooparticlesapi.event.events.entity.player

import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player

/** 暴击判定先于横扫。倍率只影响基础伤害；关闭 disableSweep 仍需通过其他横扫条件。 */
class CriticalHitEvent(player: Player, val target: Entity, val isVanillaCritical: Boolean, val vanillaMultiplier: Float) : PlayerEvent(player) {
    var isCriticalHit = isVanillaCritical
    var damageMultiplier = vanillaMultiplier
        set(value) {
            require(value.isFinite() && value >= 0F)
            field = value
        }
    var disableSweep = true
}
