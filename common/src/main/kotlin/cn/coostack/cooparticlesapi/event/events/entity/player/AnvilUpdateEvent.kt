package cn.coostack.cooparticlesapi.event.events.entity.player

import cn.coostack.cooparticlesapi.event.api.EventCancelable
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack

/** 左槽非空时重算预览。取消清空结果；空输出继续原版；自定义输出需设置正等级费用。 */
class AnvilUpdateEvent(
    player: Player, val left: ItemStack, val right: ItemStack, val name: String?,
    var cost: Long, var output: ItemStack, var materialCost: Int
) : PlayerEvent(player), EventCancelable {
    override var isCancelled = false
}
