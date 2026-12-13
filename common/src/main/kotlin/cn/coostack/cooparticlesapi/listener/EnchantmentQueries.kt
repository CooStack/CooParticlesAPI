package cn.coostack.cooparticlesapi.listener

import cn.coostack.cooparticlesapi.event.CooEventBus
import cn.coostack.cooparticlesapi.event.events.item.GetEnchantmentLevelEvent
import net.minecraft.core.Holder
import net.minecraft.core.BlockPos
import net.minecraft.world.level.Level
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.enchantment.EnchantmentInstance
import cn.coostack.cooparticlesapi.event.events.item.EnchantmentLevelSetEvent
import cn.coostack.cooparticlesapi.event.events.entity.player.PlayerEnchantItemEvent
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.enchantment.Enchantment
import net.minecraft.world.item.enchantment.ItemEnchantments
import java.util.IdentityHashMap

/** 同一线程重入同一物品时直接沿用传入的原值，不吞掉其他物品的独立查询。 */
object EnchantmentQueries {
    @JvmStatic
    fun level(world: Level, pos: BlockPos, row: Int, power: Int, stack: ItemStack, original: Int, current: Int): Int =
        CooEventBus.call(EnchantmentLevelSetEvent(world, pos, row, power, stack, original, current)).enchantLevel

    @JvmStatic
    fun applied(player: Player, stack: ItemStack, entries: List<EnchantmentInstance>) {
        CooEventBus.call(PlayerEnchantItemEvent(player, stack, entries))
    }

    private val active = ThreadLocal<IdentityHashMap<ItemStack, Boolean>>()

    @JvmStatic
    fun publish(stack: ItemStack, levels: ItemEnchantments.Mutable, target: Holder<Enchantment>?) {
        val pending = active.get() ?: IdentityHashMap<ItemStack, Boolean>().also { active.set(it) }
        if (pending.put(stack, true) != null) return
        try {
            CooEventBus.call(GetEnchantmentLevelEvent(stack, levels, target))
        } finally {
            pending.remove(stack)
            if (pending.isEmpty()) active.remove()
        }
    }
}
