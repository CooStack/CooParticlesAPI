package cn.coostack.cooparticlesapi.event.events.entity.player

import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack

/** 扣除等级后、清空输入前发布。breakChance 为本次铁砧损坏概率，通常为零到一。 */
class AnvilRepairEvent(
    player: Player, val left: ItemStack, val right: ItemStack, val output: ItemStack, var breakChance: Float
) : PlayerEvent(player)
