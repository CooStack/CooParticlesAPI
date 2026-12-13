package cn.coostack.cooparticlesapi.event.events.client

import cn.coostack.cooparticlesapi.event.api.EventCancelable
import net.minecraft.client.Minecraft
import net.minecraft.client.resources.sounds.SoundInstance
import net.minecraft.client.sounds.SoundEngine

/**
 * 音效播放请求处理前，不保证最终可听。取消将跳过本次原版处理。
 *
 * @param client 当前客户端。
 * @property sound 原始请求，保留旧版读取方式。
 * @property engine 播放引擎，旧构造器手工创建时为空。
 * @property result 实际待播放音效，置空或取消事件均阻止播放。
 */
class ClientSoundPlayEvent @JvmOverloads constructor(
    client: Minecraft,
    val sound: SoundInstance,
    val engine: SoundEngine? = null,
    var result: SoundInstance? = sound
) : ClientEvent(client), EventCancelable {
    val name: String get() = sound.location.path
    override var isCancelled = false
}
