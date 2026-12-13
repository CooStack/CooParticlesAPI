package cn.coostack.cooparticlesapi.event.events.entity.player

import cn.coostack.cooparticlesapi.event.api.EventCancelable
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.GameType

/** 服务端切换游戏模式前，可替换目标模式或取消。 */
class PlayerChangeGameModeEvent(
    player: Player,
    val currentGameMode: GameType,
    var newGameMode: GameType
) : PlayerEvent(player), EventCancelable {
    override var isCancelled: Boolean = false
}
