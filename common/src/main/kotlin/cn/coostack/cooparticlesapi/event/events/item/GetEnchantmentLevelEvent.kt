package cn.coostack.cooparticlesapi.event.events.item

import cn.coostack.cooparticlesapi.event.api.CooEvent
import net.minecraft.core.Holder
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.enchantment.Enchantment
import net.minecraft.world.item.enchantment.ItemEnchantments

/** 仅改变当前游戏逻辑查询的临时集合。targetEnchant 为空表示全量查询，stack 只读。 */
class GetEnchantmentLevelEvent(
    val stack: ItemStack,
    val enchantments: ItemEnchantments.Mutable,
    val targetEnchant: Holder<Enchantment>?
) : CooEvent()
