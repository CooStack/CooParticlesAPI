package cn.coostack.cooparticlesapi.event.events.entity.player

import net.minecraft.advancements.AdvancementHolder
import net.minecraft.world.entity.player.Player

/** 服务端首次完成该进度时触发。 */
class PlayerAdvancementEarnEvent(player: Player, val advancement: AdvancementHolder) : PlayerEvent(player)
