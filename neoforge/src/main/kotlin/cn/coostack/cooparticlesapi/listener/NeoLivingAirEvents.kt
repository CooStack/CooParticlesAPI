package cn.coostack.cooparticlesapi.listener

import cn.coostack.cooparticlesapi.CooParticlesConstants
import cn.coostack.cooparticlesapi.event.CooEventBus
import cn.coostack.cooparticlesapi.event.events.entity.living.LivingBreatheEvent
import cn.coostack.cooparticlesapi.event.events.entity.living.LivingDrownEvent
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.event.entity.living.LivingBreatheEvent as NativeBreathe
import net.neoforged.neoforge.event.entity.living.LivingDrownEvent as NativeDrown

@EventBusSubscriber(modid = CooParticlesConstants.MOD_ID)
object NeoLivingAirEvents {
    @JvmStatic @SubscribeEvent
    fun breathe(event: NativeBreathe) {
        val result = CooEventBus.call(LivingBreatheEvent(event.entity, event.canBreathe(), event.consumeAirAmount, event.refillAirAmount))
        event.setCanBreathe(result.canBreathe)
        event.consumeAirAmount = result.consumeAirAmount
        event.refillAirAmount = result.refillAirAmount
    }

    @JvmStatic @SubscribeEvent
    fun drown(event: NativeDrown) {
        val result = CooEventBus.call(LivingDrownEvent(event.entity, event.isDrowning, event.damageAmount, event.bubbleCount))
        event.isDrowning = result.isDrowning
        event.damageAmount = result.damageAmount
        event.bubbleCount = result.bubbleCount
        if (result.isCancelled) event.isCanceled = true
    }
}
