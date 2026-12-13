package cn.coostack.cooparticlesapi.event.events.client

import net.minecraft.client.Minecraft

/**
 * 滚轮输入处理正常返回后。
 *
 * @param client 当前客户端。
 * @property window 窗口句柄。
 * @property horizontal 水平增量。
 * @property vertical 垂直增量。
 */
class ClientMouseScrollPostEvent(
    client: Minecraft,
    val window: Long,
    val horizontal: Double,
    val vertical: Double
) : ClientEvent(client)
