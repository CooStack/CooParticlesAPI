package cn.coostack.cooparticlesapi.event.events.client

import cn.coostack.cooparticlesapi.event.api.EventCancelable
import net.minecraft.client.Minecraft
import net.minecraft.network.chat.Component

/**
 * 设置动作栏消息前。取消将跳过本次原版处理。
 *
 * @param client 当前客户端。
 * @property message 消息文本。
 * @property animate 是否使用彩色动画。
 */
class ClientOverlayMessageEvent(
    client: Minecraft,
    val message: Component,
    val animate: Boolean
) : ClientEvent(client), EventCancelable {
    override var isCancelled = false
}
