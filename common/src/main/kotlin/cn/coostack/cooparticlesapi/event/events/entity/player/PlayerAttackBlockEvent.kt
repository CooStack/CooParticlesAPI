package cn.coostack.cooparticlesapi.event.events.entity.player

import cn.coostack.cooparticlesapi.event.api.EventCancelable
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.entity.player.Player

/** 开始左键挖掘前，取消阻止开始挖掘。 */
class PlayerAttackBlockEvent(player: Player, val pos: BlockPos, val face: Direction?) : PlayerEvent(player), EventCancelable {
    override var isCancelled: Boolean = false
}
