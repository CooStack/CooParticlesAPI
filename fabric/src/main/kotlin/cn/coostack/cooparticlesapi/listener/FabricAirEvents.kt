package cn.coostack.cooparticlesapi.listener

import cn.coostack.cooparticlesapi.event.CooEventBus
import cn.coostack.cooparticlesapi.event.events.entity.living.LivingBreatheEvent
import cn.coostack.cooparticlesapi.event.events.entity.living.LivingDrownEvent
import net.minecraft.world.entity.LivingEntity

object FabricAirEvents {
    @JvmStatic
    fun breathe(living: LivingEntity, canBreathe: Boolean, cost: Int, refill: Int): LivingBreatheEvent =
        CooEventBus.call(LivingBreatheEvent(living, canBreathe, cost, refill))

    @JvmStatic
    fun drown(living: LivingEntity, air: Int): LivingDrownEvent =
        CooEventBus.call(LivingDrownEvent(living, air <= -20, 2.0f, 8))
}
