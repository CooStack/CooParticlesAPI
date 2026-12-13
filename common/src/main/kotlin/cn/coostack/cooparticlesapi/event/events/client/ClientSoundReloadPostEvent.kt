package cn.coostack.cooparticlesapi.event.events.client

import net.minecraft.client.Minecraft

/**
 * 音效引擎重载正常返回后。
 *
 * @param client 当前客户端。
 */
class ClientSoundReloadPostEvent(
    client: Minecraft
) : ClientEvent(client)
