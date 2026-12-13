package cn.coostack.cooparticlesapi.listener.client

import cn.coostack.cooparticlesapi.CooParticlesConstants
import cn.coostack.cooparticlesapi.event.CooEventBus
import cn.coostack.cooparticlesapi.event.events.client.ClientSoundPlayEvent
import cn.coostack.cooparticlesapi.event.events.client.ClientSoundSourceEvent
import net.minecraft.client.Minecraft
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent
import net.neoforged.neoforge.client.event.sound.PlaySoundSourceEvent
import net.neoforged.neoforge.client.event.sound.PlayStreamingSourceEvent

/** 沿用原生播放结果，不在引擎入口重复发出事件。 */
@EventBusSubscriber(modid = CooParticlesConstants.MOD_ID, value = [Dist.CLIENT])
object ClientSoundListener {
    @JvmStatic
    @SubscribeEvent
    fun play(native: PlaySoundEvent) {
        val event = CooEventBus.call(ClientSoundPlayEvent(Minecraft.getInstance(), native.originalSound, native.engine, native.sound))
        native.sound = if (event.isCancelled) null else event.result
    }

    @JvmStatic
    @SubscribeEvent
    fun staticSource(native: PlaySoundSourceEvent) {
        CooEventBus.call(ClientSoundSourceEvent.Static(native.engine, native.sound, native.channel))
    }

    @JvmStatic
    @SubscribeEvent
    fun streamingSource(native: PlayStreamingSourceEvent) {
        CooEventBus.call(ClientSoundSourceEvent.Streaming(native.engine, native.sound, native.channel))
    }
}
