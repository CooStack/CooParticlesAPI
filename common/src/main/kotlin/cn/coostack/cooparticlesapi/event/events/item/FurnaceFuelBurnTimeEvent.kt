package cn.coostack.cooparticlesapi.event.events.item

import cn.coostack.cooparticlesapi.event.api.CooEvent
import cn.coostack.cooparticlesapi.event.api.EventCancelable
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.RecipeType

/** 非负燃时写入后自动取消后续处理。取消本身不清零，禁用燃料须写入零。 */
class FurnaceFuelBurnTimeEvent(val itemStack: ItemStack, initialTime: Int, val recipeType: RecipeType<*>?) : CooEvent(), EventCancelable {
    override var isCancelled = false
    var burnTime = initialTime
        set(value) {
            if (value < 0) return
            field = value
            isCancelled = true
        }
}
