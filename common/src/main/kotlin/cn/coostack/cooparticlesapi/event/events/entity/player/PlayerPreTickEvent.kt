package cn.coostack.cooparticlesapi.event.events.entity.player

import net.minecraft.world.entity.player.Player

/** 玩家开始本次更新，两侧分别触发。 */
class PlayerPreTickEvent(player: Player) : PlayerEvent(player)
