package cn.coostack.cooparticlesapi.event.events.item

import cn.coostack.cooparticlesapi.event.api.CooEvent
import net.minecraft.core.BlockPos
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level

/** 附魔台逐行计算：enchantRow 从零开始，power 为书架强度，enchantLevel 为可替换的等级要求。 */
class EnchantmentLevelSetEvent(
    val level: Level, val pos: BlockPos, val enchantRow: Int, val power: Int,
    val item: ItemStack, val originalLevel: Int, var enchantLevel: Int
) : CooEvent()
