package cn.coostack.cooparticlesapi.event.events.client

import net.minecraft.client.Minecraft

/**
 * 窗口尺寸更新前。
 *
 * @param client 当前客户端。
 */
class ClientDisplayResizePreEvent(
    client: Minecraft
) : ClientEvent(client)
