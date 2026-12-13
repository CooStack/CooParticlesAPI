package cn.coostack.cooparticlesapi.event.events.entity.player

import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player

/** 服务端开始向玩家同步目标实体。 */
class PlayerStartTrackingEvent(player: Player, val target: Entity) : PlayerEvent(player)
