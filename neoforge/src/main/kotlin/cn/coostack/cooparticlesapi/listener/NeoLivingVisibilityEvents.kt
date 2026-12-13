package cn.coostack.cooparticlesapi.listener

import cn.coostack.cooparticlesapi.CooParticlesConstants
import cn.coostack.cooparticlesapi.event.CooEventBus
import cn.coostack.cooparticlesapi.event.events.entity.living.LivingVisibilityEvent
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.event.entity.living.LivingEvent

@EventBusSubscriber(modid = CooParticlesConstants.MOD_ID)
object NeoLivingVisibilityEvents {
    @JvmStatic
    @SubscribeEvent
    fun visibility(native: LivingEvent.LivingVisibilityEvent) {
        val event = LivingVisibilityEvent(native.entity, native.lookingEntity, native.visibilityModifier)
        CooEventBus.call(event)
        native.modifyVisibility(event.multiplier)
    }
}
