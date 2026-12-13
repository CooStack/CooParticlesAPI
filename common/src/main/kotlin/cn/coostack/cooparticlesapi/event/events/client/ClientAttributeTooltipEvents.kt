package cn.coostack.cooparticlesapi.event.events.client

import cn.coostack.cooparticlesapi.event.api.CooEvent
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.EquipmentSlotGroup
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag

/** 本次属性行筛选条件。隐藏整组时也隐藏其标题，修改只影响提示文本。 */
class ClientGatherSkippedAttributeTooltipsEvent(
    val stack: ItemStack,
    val context: Item.TooltipContext,
    val player: Player?,
    val flag: TooltipFlag,
    var skipAll: Boolean
) : CooEvent() {
    val skippedIds = mutableSetOf<ResourceLocation>()
    val skippedGroups = mutableSetOf<EquipmentSlotGroup>()
}

/** 原版属性行处理结束后追加文本。即便物品隐藏原版属性也会触发，可通过 [shouldShow] 判断。 */
class ClientAddAttributeTooltipsEvent(
    val stack: ItemStack,
    val context: Item.TooltipContext,
    val player: Player?,
    val flag: TooltipFlag,
    val shouldShow: Boolean
) : CooEvent() {
    val lines = mutableListOf<Component>()
}
