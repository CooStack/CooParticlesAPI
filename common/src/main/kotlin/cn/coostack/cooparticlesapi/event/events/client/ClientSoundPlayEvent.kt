package cn.coostack.cooparticlesapi.event.events.client

import cn.coostack.cooparticlesapi.event.api.EventCancelable
import net.minecraft.client.Minecraft
import net.minecraft.client.resources.sounds.SoundInstance

/**
 * 音效播放请求处理前，不保证最终可听。取消将跳过本次原版处理。
 *
 * @param client 当前客户端。
 * @property sound 请求播放的音效。
 */
class ClientSoundPlayEvent(
    client: Minecraft,
    val sound: SoundInstance
) : ClientEvent(client), EventCancelable {
    override var isCancelled = false
}
