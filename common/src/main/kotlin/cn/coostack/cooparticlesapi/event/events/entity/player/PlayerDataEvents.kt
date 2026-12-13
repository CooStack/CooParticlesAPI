package cn.coostack.cooparticlesapi.event.events.entity.player

import cn.coostack.cooparticlesapi.event.api.EventCancelable
import net.minecraft.stats.Stat
import net.minecraft.world.entity.SlotAccess
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.ClickAction
import net.minecraft.world.inventory.Slot
import net.minecraft.world.item.ItemStack

/** 统计表写入前的目标统计及绝对值，取消将保留旧记录。 */
class StatAwardEvent(player: Player, var stat: Stat<*>, var value: Int) : PlayerEvent(player), EventCancelable {
    override var isCancelled = false
}

/** 点击物品槽时触发，取消代表已接管处理。可通过 carriedSlotAccess 替换光标物品。 */
class ItemStackedOnOtherEvent(
    player: Player,
    val carriedItem: ItemStack,
    val stackedOnItem: ItemStack,
    val slot: Slot,
    val clickAction: ClickAction,
    val carriedSlotAccess: SlotAccess
) : PlayerEvent(player), EventCancelable {
    override var isCancelled = false
}

/** 服务端玩家从酿造台取出包含药水的物品。 */
class PlayerBrewedPotionEvent(player: Player, val stack: ItemStack) : PlayerEvent(player)
