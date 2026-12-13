package cn.coostack.cooparticlesapi.listener

import cn.coostack.cooparticlesapi.event.CooEventBus
import cn.coostack.cooparticlesapi.event.events.world.PlayLevelSoundEvent
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.event.PlayLevelSoundEvent as NativeSound

/** 从原生当前值继续修改，保留先前监听器的调整。 */
@EventBusSubscriber
object NeoLevelSoundListener {
    @SubscribeEvent
    fun play(native: NativeSound) {
        val event = when (native) {
            is NativeSound.AtPosition -> PlayLevelSoundEvent.AtPosition(native.level, native.position, native.sound,
                native.source, native.originalVolume, native.originalPitch)
            is NativeSound.AtEntity -> PlayLevelSoundEvent.AtEntity(native.entity, native.sound,
                native.source, native.originalVolume, native.originalPitch)
            else -> return
        }
        event.newVolume = native.newVolume
        event.newPitch = native.newPitch
        CooEventBus.call(event)
        native.sound = event.sound
        native.source = event.source
        native.newVolume = event.newVolume
        native.newPitch = event.newPitch
        if (event.isCancelled) native.isCanceled = true
    }
}
