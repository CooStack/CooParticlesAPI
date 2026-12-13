package cn.coostack.cooparticlesapi.listener

import cn.coostack.cooparticlesapi.CooParticlesConstants
import cn.coostack.cooparticlesapi.event.CooEventBus
import cn.coostack.cooparticlesapi.event.events.entity.living.LivingDropsEvent
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent as NativeDrops

/** 原地修改原生掉落集合，由平台统一生成物品。 */
@EventBusSubscriber(modid = CooParticlesConstants.MOD_ID)
object NeoLivingDropsEvents {
    @JvmStatic @SubscribeEvent
    fun drop(event: NativeDrops) {
        val result = CooEventBus.call(LivingDropsEvent(event.entity, event.source, event.drops, event.isRecentlyHit))
        if (result.isCancelled) event.isCanceled = true
    }
}
