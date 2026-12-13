package cn.coostack.cooparticlesapi.event.events.item

import cn.coostack.cooparticlesapi.event.api.CooEvent
import cn.coostack.cooparticlesapi.event.api.EventCancelable
import net.minecraft.world.item.ItemStack

/** 砂轮两阶段共享输入与经验点，预览的负数表示沿用原版经验算法。 */
abstract class GrindstoneEvent(val topItem: ItemStack, val bottomItem: ItemStack, var xp: Int) : CooEvent(), EventCancelable {
    override var isCancelled = false

    /** 空结果继续原版，取消则清空预览。 */
    class OnPlaceItem(top: ItemStack, bottom: ItemStack, xp: Int, var output: ItemStack) : GrindstoneEvent(top, bottom, xp)

    /** 结果已取走，取消只跳过经验、音效和输入替换。 */
    class OnTakeItem(top: ItemStack, bottom: ItemStack, xp: Int, var newTopItem: ItemStack, var newBottomItem: ItemStack) :
        GrindstoneEvent(top, bottom, xp)
}
