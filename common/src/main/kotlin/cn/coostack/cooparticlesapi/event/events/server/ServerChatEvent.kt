package cn.coostack.cooparticlesapi.event.events.server

import cn.coostack.cooparticlesapi.event.api.EventCancelable
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerPlayer

/**
 * 玩家聊天广播前同步派发，不含命令。修改展示内容不会重写签名正文。
 * @property player 发送消息的玩家
 * @property rawText 原始聊天文本
 * @property message 将要广播的展示内容
 */
class ServerChatEvent(val player: ServerPlayer, val rawText: String, var message: Component) :
    ServerEvent(player.serverLevel().server), EventCancelable {
    /** 取消本次广播。 */
    override var isCancelled = false
}
