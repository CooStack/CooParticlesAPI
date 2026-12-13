package cn.coostack.cooparticlesapi.event.events.entity.player

import net.minecraft.world.entity.player.Player
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult

/** 使用手中物品前；结果为 PASS 时沿用原版行为。 */
class PlayerUseItemEvent(player: Player, val hand: InteractionHand) : PlayerEvent(player) {
    /** 非 PASS 结果将替代原版调用。 */
    var result: InteractionResult = InteractionResult.PASS
}
