package cn.coostack.cooparticlesapi.listener

import cn.coostack.cooparticlesapi.event.CooEventBus
import cn.coostack.cooparticlesapi.event.events.entity.player.PlayerRespawnPositionEvent
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.level.portal.DimensionTransition

/** 每次重生单独选择目标，保留先前平台监听器的修改。 */
object RespawnPositions {
    @JvmStatic
    @JvmOverloads
    fun select(player: ServerPlayer, original: DimensionTransition, fromEnd: Boolean,
               current: DimensionTransition = original, copy: Boolean = !original.missingRespawnBlock()): PlayerRespawnPositionEvent {
        val event = PlayerRespawnPositionEvent(player, original, fromEnd)
        event.dimensionTransition = current
        event.copyOriginalSpawnPosition = copy
        return CooEventBus.call(event)
    }
}
