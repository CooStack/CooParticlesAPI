package cn.coostack.cooparticlesapi.event.events.entity.player

import net.minecraft.world.entity.player.Player

/** 玩家醒来前，参数表示是否立即醒来、是否刷新世界睡眠列表。 */
class PlayerWakeUpEvent(player: Player, val immediately: Boolean, val updateLevel: Boolean) : PlayerEvent(player)
