package cn.coostack.cooparticlesapi.event.events.entity.player

import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.level.portal.DimensionTransition

/** 服务端已选定原版目标但尚未创建新玩家。替换本次目标不改变是否复制旧重生点，也不撤销重生锚消耗。 */
class PlayerRespawnPositionEvent(
    player: ServerPlayer,
    val originalDimensionTransition: DimensionTransition,
    val isFromEndFight: Boolean
) : PlayerEvent(player) {
    var dimensionTransition = originalDimensionTransition
    var copyOriginalSpawnPosition = !originalDimensionTransition.missingRespawnBlock()
}
