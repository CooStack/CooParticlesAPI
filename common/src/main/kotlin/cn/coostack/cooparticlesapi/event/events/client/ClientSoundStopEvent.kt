package cn.coostack.cooparticlesapi.event.events.client

import net.minecraft.client.Minecraft
import net.minecraft.client.resources.sounds.SoundInstance

/**
 * 请求停止单个音效时。
 *
 * @param client 当前客户端。
 * @property sound 请求停止的音效。
 */
class ClientSoundStopEvent(
    client: Minecraft,
    val sound: SoundInstance
) : ClientEvent(client)
