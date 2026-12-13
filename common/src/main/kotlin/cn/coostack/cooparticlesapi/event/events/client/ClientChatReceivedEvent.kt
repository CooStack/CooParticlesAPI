package cn.coostack.cooparticlesapi.event.events.client

import cn.coostack.cooparticlesapi.event.api.CooEvent
import cn.coostack.cooparticlesapi.event.api.EventCancelable
import net.minecraft.Util
import net.minecraft.network.chat.ChatType
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.PlayerChatMessage
import java.util.UUID

/**
 * 客户端接收消息，伪装聊天直接使用本类，玩家和系统消息仅派发对应子类。
 * @property boundChatType 已绑定的聊天类型，系统消息为空。
 * @property message 待展示组件，应替换整个组件而非原地修改签名消息的内容。
 * @property sender 发送方标识，无玩家来源时为 [Util.NIL_UUID]。
 */
open class ClientChatReceivedEvent(
    val boundChatType: ChatType.Bound?, var message: Component, val sender: UUID
) : CooEvent(), EventCancelable {
    override var isCancelled = false

    /**
     * 通过屏蔽和过滤检查的玩家消息。
     * @param boundChatType 绑定的类型。
     * @param message 过滤、装饰后的显示文本。
     * @property playerChatMessage 原始消息，改写展示文本不改变其签名。
     * @param sender 玩家标识。
     */
    class Player(
        boundChatType: ChatType.Bound, message: Component, val playerChatMessage: PlayerChatMessage, sender: UUID
    ) : ClientChatReceivedEvent(boundChatType, message, sender)

    /**
     * 系统消息。
     * @param message 待显示内容。
     * @property overlay 是否显示在动作栏。
     */
    class System(message: Component, val overlay: Boolean) : ClientChatReceivedEvent(null, message, Util.NIL_UUID)
}
