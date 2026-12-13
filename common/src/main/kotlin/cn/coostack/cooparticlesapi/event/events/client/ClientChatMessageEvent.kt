package cn.coostack.cooparticlesapi.event.events.client

import cn.coostack.cooparticlesapi.event.api.EventCancelable
import net.minecraft.client.GuiMessageTag
import net.minecraft.client.Minecraft
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MessageSignature

/**
 * 聊天栏添加消息前，仅影响本地展示。取消将跳过本次原版处理。
 *
 * @param client 当前客户端。
 * @property message 消息文本。
 * @property signature 可选的消息签名。
 * @property tag 可选的消息标识。
 */
class ClientChatMessageEvent(
    client: Minecraft,
    val message: Component,
    val signature: MessageSignature?,
    val tag: GuiMessageTag?
) : ClientEvent(client), EventCancelable {
    override var isCancelled = false
}
