package cn.coostack.cooparticlesapi.event.events.entity.player

import net.minecraft.world.entity.player.Player

/** 客户端左键空挥并重置攻击冷却后的通知，不发送网络包。 */
class PlayerLeftClickEmptyEvent(player: Player) : PlayerEvent(player)
