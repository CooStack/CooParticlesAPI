package cn.coostack.cooparticlesapi.event.events.client

import cn.coostack.cooparticlesapi.event.api.CooEvent
import net.minecraft.client.multiplayer.MultiPlayerGameMode
import net.minecraft.client.player.LocalPlayer
import net.minecraft.network.Connection

/**
 * 客户端本地玩家的连接生命周期。仅退出阶段允许缺少上下文。
 * @property multiPlayerGameMode 当前客户端交互控制器。
 * @property player 当前玩家，替换时指向新实例。
 * @property connection 玩家所属网络连接，退出时可能已经关闭。
 */
sealed class ClientPlayerNetworkEvent : CooEvent() {
    abstract val multiPlayerGameMode: MultiPlayerGameMode?
    abstract val player: LocalPlayer?
    abstract val connection: Connection?

    /** 登录包处理期间，重置位置后、设置实体编号并加入世界前。 */
    class LoggingIn(
        override val multiPlayerGameMode: MultiPlayerGameMode,
        override val player: LocalPlayer,
        override val connection: Connection
    ) : ClientPlayerNetworkEvent()

    /** 清空客户端控制器前触发，未进入世界时三个参数均可为空。 */
    class LoggingOut(
        override val multiPlayerGameMode: MultiPlayerGameMode?,
        override val player: LocalPlayer?,
        override val connection: Connection?
    ) : ClientPlayerNetworkEvent()

    /**
     * 重生包替换本地玩家，包含切换维度，并不表示重新登录。
     * @property oldPlayer 替换前的玩家。
     * @property newPlayer 重置位置后、加入世界前的新玩家。
     */
    class Clone(
        override val multiPlayerGameMode: MultiPlayerGameMode,
        val oldPlayer: LocalPlayer,
        val newPlayer: LocalPlayer,
        override val connection: Connection
    ) : ClientPlayerNetworkEvent() {
        override val player: LocalPlayer get() = newPlayer
    }
}
