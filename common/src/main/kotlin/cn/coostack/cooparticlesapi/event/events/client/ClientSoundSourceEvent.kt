package cn.coostack.cooparticlesapi.event.events.client

import cn.coostack.cooparticlesapi.event.api.CooEvent
import com.mojang.blaze3d.audio.Channel
import net.minecraft.client.resources.sounds.SoundInstance
import net.minecraft.client.sounds.SoundEngine

/**
 * 在音频线程调用声道播放后派发，不可取消。不要跨线程保存声道或阻塞等待游戏线程。
 * @property engine 当前引擎。
 * @property sound 替换后实际播放的声音。
 * @property channel 已绑定缓冲或流的声道。
 */
sealed class ClientSoundSourceEvent(val engine: SoundEngine, val sound: SoundInstance, val channel: Channel) : CooEvent() {
    val name: String get() = sound.location.path

    /** 静态缓冲音源。 */
    class Static(engine: SoundEngine, sound: SoundInstance, channel: Channel) : ClientSoundSourceEvent(engine, sound, channel)

    /** 流式音源。 */
    class Streaming(engine: SoundEngine, sound: SoundInstance, channel: Channel) : ClientSoundSourceEvent(engine, sound, channel)
}
