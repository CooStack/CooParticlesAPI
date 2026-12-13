package cn.coostack.cooparticlesapi.event.events.client

import cn.coostack.cooparticlesapi.event.api.EventCancelable
import net.minecraft.client.Minecraft
import net.minecraft.network.chat.Component

/**
 * 设置副标题前。取消将跳过本次原版处理。
 *
 * @param client 当前客户端。
 * @property subtitle 副标题，空值表示清除。
 */
class ClientSubtitleEvent(
    client: Minecraft,
    val subtitle: Component?
) : ClientEvent(client), EventCancelable {
    override var isCancelled = false
}
