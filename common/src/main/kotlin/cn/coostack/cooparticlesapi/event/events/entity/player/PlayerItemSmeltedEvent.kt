package cn.coostack.cooparticlesapi.event.events.entity.player

import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack

/** 玩家取出熔炉产物时触发。 */
class PlayerItemSmeltedEvent(player: Player, val smelting: ItemStack) : PlayerEvent(player)
