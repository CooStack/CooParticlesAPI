package cn.coostack.cooparticlesapi.event.events.entity.player

import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.enchantment.EnchantmentInstance

/** 附魔已写入物品，提供实际结果和本次附魔列表。 */
class PlayerEnchantItemEvent(player: Player, val enchantedItem: ItemStack, val enchantments: List<EnchantmentInstance>) : PlayerEvent(player)
