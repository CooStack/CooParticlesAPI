package cn.coostack.cooparticlesapi.event.events.entity.player

import net.minecraft.world.entity.player.Player

/** 幻翼候选群体。空值沿用原版规则，允许时仍须通过生成位置检查。 */
class PlayerSpawnPhantomsEvent(player: Player, var phantomsToSpawn: Int) : PlayerEvent(player) {
    var result: Boolean? = null
}
