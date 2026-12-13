package cn.coostack.cooparticlesapi.event.events.client

import net.minecraft.client.Minecraft

/**
 * 窗口尺寸更新正常返回后。
 *
 * @param client 当前客户端。
 */
class ClientDisplayResizePostEvent(
    client: Minecraft
) : ClientEvent(client)
