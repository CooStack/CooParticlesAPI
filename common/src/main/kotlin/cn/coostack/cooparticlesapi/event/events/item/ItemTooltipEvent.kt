package cn.coostack.cooparticlesapi.event.events.item

import cn.coostack.cooparticlesapi.event.api.CooEvent
import net.minecraft.network.chat.Component
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag

/** 生成物品提示时触发，玩家可能为空，可就地修改提示行。 */
class ItemTooltipEvent(
    val player: Player?,
    val stack: ItemStack,
    val context: Item.TooltipContext,
    val flags: TooltipFlag,
    val lines: MutableList<Component>
) : CooEvent()
