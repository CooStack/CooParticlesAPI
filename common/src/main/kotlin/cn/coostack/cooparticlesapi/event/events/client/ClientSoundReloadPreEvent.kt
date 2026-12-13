package cn.coostack.cooparticlesapi.event.events.client

import net.minecraft.client.Minecraft

/**
 * 音效引擎重载前。
 *
 * @param client 当前客户端。
 */
class ClientSoundReloadPreEvent(
    client: Minecraft
) : ClientEvent(client)
