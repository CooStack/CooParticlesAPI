package cn.coostack.cooparticlesapi.event.events.entity.player

import cn.coostack.cooparticlesapi.event.api.EventCancelable
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.entity.player.Player

/** 开始后的挖掘动作。取消只影响本次处理，不重置已有进度。 */
class PlayerMiningEvent(player: Player, val pos: BlockPos, val face: Direction?, val action: Action) :
    PlayerEvent(player), EventCancelable {
    override var isCancelled = false
    /** 保留阶段独立判定；停止、中止和持续阶段没有方块攻击操作。 */
    var useBlock = PlayerUseBlockEvent.Decision.DEFAULT
    /** 持续阶段禁止时跳过本轮完成检查，不回滚已有进度。 */
    var useItem = PlayerUseBlockEvent.Decision.DEFAULT

    /**
     * 挖掘开始后的阶段，不用于网络序列化。CLIENT_HOLD 是客户端累计进度后的持续检查，
     * STOP 为服务端收到完成请求，ABORT 为服务端收到放弃请求；两种请求都不保证动作成功。
     * 开始阶段仍由 PlayerAttackBlockEvent 单独发布。
     */
    enum class Action { CLIENT_HOLD, STOP, ABORT }
}
