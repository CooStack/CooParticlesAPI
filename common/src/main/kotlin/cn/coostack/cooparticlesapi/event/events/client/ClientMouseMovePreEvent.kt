package cn.coostack.cooparticlesapi.event.events.client

import net.minecraft.client.Minecraft

/**
 * 鼠标移动处理前。
 *
 * @param client 当前客户端。
 * @property window 窗口句柄。
 * @property x 窗口横坐标。
 * @property y 窗口纵坐标。
 */
class ClientMouseMovePreEvent(
    client: Minecraft,
    val window: Long,
    val x: Double,
    val y: Double
) : ClientEvent(client)
