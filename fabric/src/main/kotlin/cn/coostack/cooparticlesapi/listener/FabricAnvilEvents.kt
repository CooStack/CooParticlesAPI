package cn.coostack.cooparticlesapi.listener

import cn.coostack.cooparticlesapi.event.CooEventBus
import cn.coostack.cooparticlesapi.event.events.entity.player.AnvilRepairEvent
import cn.coostack.cooparticlesapi.event.events.entity.player.AnvilUpdateEvent
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack

/** 返回空值表示继续原版计算；取消优先于监听器指定的输出。 */
object FabricAnvilEvents {
    @JvmStatic
    fun preview(player: Player, left: ItemStack, right: ItemStack, name: String?): AnvilUpdateEvent? {
        if (left.isEmpty) return null
        val event = CooEventBus.call(AnvilUpdateEvent(player, left, right, name, 0L, ItemStack.EMPTY, 0))
        if (event.isCancelled) {
            event.output = ItemStack.EMPTY
            event.cost = 0L
            event.materialCost = 0
        } else if (event.output.isEmpty) return null
        return event
    }

    @JvmStatic
    fun repair(player: Player, left: ItemStack, right: ItemStack, output: ItemStack): Float =
        CooEventBus.call(AnvilRepairEvent(player, left, right, output, 0.12F)).breakChance

    private val chance = ThreadLocal<Float>()

    /** 原版执行器同步调用静态方法，嵌套取出或异常退出时恢复外层概率。 */
    @JvmStatic
    fun withChance(value: Float, action: Runnable) {
        val previous = chance.get()
        try {
            chance.set(value)
            action.run()
        } finally {
            if (previous == null) chance.remove() else chance.set(previous)
        }
    }

    @JvmStatic
    fun chance(original: Float): Float = chance.get() ?: original
}
