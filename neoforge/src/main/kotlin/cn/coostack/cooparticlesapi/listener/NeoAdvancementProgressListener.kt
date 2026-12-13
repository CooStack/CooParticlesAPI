package cn.coostack.cooparticlesapi.listener

import cn.coostack.cooparticlesapi.event.CooEventBus
import cn.coostack.cooparticlesapi.event.events.entity.player.PlayerAdvancementProgressEvent
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.event.entity.player.AdvancementEvent.AdvancementProgressEvent
import net.neoforged.neoforge.event.entity.player.AdvancementEvent.AdvancementProgressEvent.ProgressType

@EventBusSubscriber
object NeoAdvancementProgressListener {
    @JvmStatic
    @SubscribeEvent
    fun progress(event: AdvancementProgressEvent) {
        CooEventBus.call(PlayerAdvancementProgressEvent(
            event.entity, event.advancement, event.advancementProgress, event.criterionName,
            event.progressType == ProgressType.GRANT
        ))
    }
}
