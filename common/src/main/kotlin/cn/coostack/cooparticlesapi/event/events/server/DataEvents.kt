package cn.coostack.cooparticlesapi.event.events.server

import cn.coostack.cooparticlesapi.event.api.CooEvent
import net.minecraft.core.RegistryAccess
import net.minecraft.server.level.ServerPlayer
import net.minecraft.server.players.PlayerList
import net.minecraft.world.Difficulty

/** 难度写入前通知，包含服务端设置复制和客户端世界数据更新。 */
class DifficultyChangeEvent(val difficulty: Difficulty, val oldDifficulty: Difficulty) : CooEvent()

/** 专用服务器或客户端开始关闭。单独退出存档不会触发。 */
class GameShuttingDownEvent : CooEvent()

/** 标签应用完毕后通知。单人游戏客户端接收标签时无需重复更新静态数据。 */
class TagsUpdatedEvent(
    val registryAccess: RegistryAccess,
    val fromClientPacket: Boolean,
    val shouldUpdateStaticData: Boolean
) : CooEvent()

/** 发送配方之前触发。登录时指定玩家，重载时面向在线玩家。 */
class OnDatapackSyncEvent(val playerList: PlayerList, val player: ServerPlayer?) : CooEvent() {
    val relevantPlayers: List<ServerPlayer> get() = player?.let { listOf(it) } ?: playerList.players
}
