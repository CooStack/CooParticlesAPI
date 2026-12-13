package cn.coostack.cooparticlesapi.event.events.client

import cn.coostack.cooparticlesapi.event.api.CooEvent
import net.minecraft.client.multiplayer.PlayerInfo
import net.minecraft.world.level.GameType

/** 客户端更新玩家信息中的游戏模式前通知，也适用于远程玩家。 */
class ClientPlayerChangeGameTypeEvent(
    val info: PlayerInfo,
    val currentGameType: GameType,
    val newGameType: GameType
) : CooEvent()
