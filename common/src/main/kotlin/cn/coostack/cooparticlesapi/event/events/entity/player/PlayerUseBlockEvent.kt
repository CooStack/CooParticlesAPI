package cn.coostack.cooparticlesapi.event.events.entity.player

import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.BlockHitResult

/**
 * 玩家方块交互前同步发布，两端独立处理，不自动同步。
 * @param player 当前玩家
 * @property hand 交互手
 * @property hit 本次命中
 */
class PlayerUseBlockEvent(player: Player, val hand: InteractionHand, val hit: BlockHitResult) : PlayerEvent(player) {
    /** PASS 继续原版，其他结果跳过原版交互。 */
    var result: InteractionResult = InteractionResult.PASS

    /** 方块响应判定，独立于物品使用。 */
    var useBlock = Decision.DEFAULT

    /** 方块未消费交互时的物品使用判定。 */
    var useItem = Decision.DEFAULT

    /**
     * 单次交互的局部判定。DEFAULT 保留原版条件，ALLOW 允许进入对应分支，DENY 跳过该分支。
     * 非 PASS 的整体结果优先；允许物品不会强行继续已由方块消费的操作。两端分别判定，不自动同步。
     */
    enum class Decision { DEFAULT, ALLOW, DENY }
}
