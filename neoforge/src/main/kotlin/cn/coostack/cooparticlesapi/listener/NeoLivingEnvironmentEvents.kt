package cn.coostack.cooparticlesapi.listener

import cn.coostack.cooparticlesapi.CooParticlesConstants
import cn.coostack.cooparticlesapi.event.CooEventBus
import cn.coostack.cooparticlesapi.event.events.entity.living.EnderManAngerEvent
import cn.coostack.cooparticlesapi.event.events.entity.living.EntityMobGriefingEvent
import cn.coostack.cooparticlesapi.event.events.entity.living.LivingDestroyBlockEvent
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.event.entity.EntityMobGriefingEvent as Griefing
import net.neoforged.neoforge.event.entity.living.EnderManAngerEvent as Anger
import net.neoforged.neoforge.event.entity.living.LivingDestroyBlockEvent as Destroy

@EventBusSubscriber(modid = CooParticlesConstants.MOD_ID)
object NeoLivingEnvironmentEvents {
    @JvmStatic @SubscribeEvent
    fun grief(event: Griefing) {
        val entity = event.entity ?: return
        event.setCanGrief(CooEventBus.call(EntityMobGriefingEvent(entity, event.isMobGriefingEnabled, event.canGrief())).canGrief)
    }

    @JvmStatic @SubscribeEvent
    fun anger(event: Anger) {
        if (CooEventBus.call(EnderManAngerEvent(event.entity, event.player)).isCancelled) event.isCanceled = true
    }

    @JvmStatic @SubscribeEvent
    fun destroy(event: Destroy) {
        if (CooEventBus.call(LivingDestroyBlockEvent(event.entity, event.pos, event.state)).isCancelled) event.isCanceled = true
    }
}
