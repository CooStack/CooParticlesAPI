package cn.coostack.cooparticlesapi.event.events.entity.player

import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.player.Player

/** 客户端未命中且本次交互手为空时通知；两只手可能分别触发。 */
class PlayerRightClickEmptyEvent(player: Player, val hand: InteractionHand) : PlayerEvent(player)
