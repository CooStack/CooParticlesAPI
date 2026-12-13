package cn.coostack.cooparticlesapi.event.events.entity.player

import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack

/** 服务端拾取成功后；originalStack 为拾取前副本，实体持有剩余物品。 */
class PlayerItemPickupPostEvent(
    player: Player,
    val itemEntity: ItemEntity,
    val originalStack: ItemStack
) : PlayerEvent(player)
