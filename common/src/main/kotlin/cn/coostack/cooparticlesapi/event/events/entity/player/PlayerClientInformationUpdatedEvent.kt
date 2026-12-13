package cn.coostack.cooparticlesapi.event.events.entity.player

import net.minecraft.server.level.ClientInformation
import net.minecraft.world.entity.player.Player

/** 服务端收到玩家的客户端设置时触发。 */
class PlayerClientInformationUpdatedEvent(
    player: Player,
    val oldInformation: ClientInformation,
    val updatedInformation: ClientInformation
) : PlayerEvent(player)
