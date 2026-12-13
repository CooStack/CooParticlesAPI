package cn.coostack.cooparticlesapi.event.events.entity.player

import net.minecraft.world.Container
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack

/** 玩家取出合成结果，材料容器仅在回调期间有效。 */
class PlayerItemCraftedEvent(player: Player, val crafting: ItemStack, val inventory: Container) : PlayerEvent(player)
