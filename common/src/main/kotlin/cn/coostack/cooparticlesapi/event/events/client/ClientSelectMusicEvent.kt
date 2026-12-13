package cn.coostack.cooparticlesapi.event.events.client

import cn.coostack.cooparticlesapi.event.api.CooEvent
import cn.coostack.cooparticlesapi.event.api.EventCancelable
import net.minecraft.client.resources.sounds.SoundInstance
import net.minecraft.sounds.Music

/** 将 [music] 置空可停止当前音乐。取消只向后续监听器声明本次选择已处理。 */
class ClientSelectMusicEvent(
    val originalMusic: Music,
    val playingMusic: SoundInstance?,
    var music: Music?
) : CooEvent(), EventCancelable {
    override var isCancelled = false
}
