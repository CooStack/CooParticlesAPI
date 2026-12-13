package cn.coostack.cooparticlesapi.event.events.item

import cn.coostack.cooparticlesapi.event.api.CooEvent
import cn.coostack.cooparticlesapi.event.api.EventCancelable
import net.minecraft.world.item.ItemStack

/** 酿造台槽位。前三槽为药水，随后为原料与燃料。 */
sealed class PotionBrewEvent(private val stacks: MutableList<ItemStack>) : CooEvent() {
    val length get() = stacks.size
    fun getItem(index: Int): ItemStack = stacks.getOrNull(index) ?: ItemStack.EMPTY
    fun setItem(index: Int, stack: ItemStack) {
        if (index in stacks.indices) stacks[index] = stack
    }

    /** 修改副本后需取消事件才会写回。 */
    class Pre(stacks: MutableList<ItemStack>) : PotionBrewEvent(stacks), EventCancelable {
        override var isCancelled = false
    }

    /** 原料扣除前触发，修改直接作用于酿造台。 */
    class Post(stacks: MutableList<ItemStack>) : PotionBrewEvent(stacks)
}
