package cn.coostack.cooparticlesapi.event.events.entity.player

import cn.coostack.cooparticlesapi.event.api.EventCancelable
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.entity.player.Player

/** 开始左键挖掘前，取消阻止开始挖掘。 */
class PlayerAttackBlockEvent(player: Player, val pos: BlockPos, val face: Direction?) : PlayerEvent(player), EventCancelable {
    override var isCancelled: Boolean = false
    /** 仅控制方块攻击回调，不替代原版挖掘资格检查。 */
    var useBlock = PlayerUseBlockEvent.Decision.DEFAULT
    /** 客户端开始挖掘预测时是否继续处理工具。 */
    var useItem = PlayerUseBlockEvent.Decision.DEFAULT
}
