package cn.coostack.cooparticlesapi.event.events.client

import cn.coostack.cooparticlesapi.event.api.EventCancelable
import net.minecraft.client.Minecraft

/**
 * 滚轮输入处理前。取消将跳过本次原版处理。
 *
 * @param client 当前客户端。
 * @property window 窗口句柄。
 * @property horizontal 水平增量。
 * @property vertical 垂直增量。
 */
class ClientMouseScrollPreEvent(
    client: Minecraft,
    val window: Long,
    val horizontal: Double,
    val vertical: Double
) : ClientEvent(client), EventCancelable {
    override var isCancelled = false
}
