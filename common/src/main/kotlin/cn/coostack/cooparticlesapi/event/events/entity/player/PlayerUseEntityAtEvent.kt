package cn.coostack.cooparticlesapi.event.events.entity.player

import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.Vec3

/** 精确交互；localPos 为相对目标原点的命中位置，父类监听器收到同一实例。 */
class PlayerUseEntityAtEvent(player: Player, hand: InteractionHand, target: Entity, val localPos: Vec3) :
    PlayerUseEntityEvent(player, hand, target)
