package cn.coostack.cooparticlesapi.listener

import cn.coostack.cooparticlesapi.event.CooEventBus
import cn.coostack.cooparticlesapi.event.events.item.GrindstoneEvent
import net.minecraft.world.item.ItemStack

/** 每次预览独立计算，空输出不接管原版。 */
object FabricGrindstoneEvents {
    @JvmStatic
    fun preview(top: ItemStack, bottom: ItemStack): GrindstoneEvent.OnPlaceItem? {
        val event = CooEventBus.call(GrindstoneEvent.OnPlaceItem(top, bottom, -1, ItemStack.EMPTY))
        if (event.isCancelled) {
            event.output = ItemStack.EMPTY
            event.xp = -1
        } else if (event.output.isEmpty) return null
        return event
    }

    @JvmStatic
    fun take(top: ItemStack, bottom: ItemStack, xp: Int): GrindstoneEvent.OnTakeItem? =
        CooEventBus.call(GrindstoneEvent.OnTakeItem(top, bottom, xp, ItemStack.EMPTY, ItemStack.EMPTY)).takeUnless { it.isCancelled }
}
