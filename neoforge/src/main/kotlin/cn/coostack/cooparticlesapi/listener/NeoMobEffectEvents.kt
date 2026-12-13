package cn.coostack.cooparticlesapi.listener

import cn.coostack.cooparticlesapi.event.CooEventBus
import cn.coostack.cooparticlesapi.event.events.entity.living.MobEffectRemoveEvent
import cn.coostack.cooparticlesapi.event.events.entity.living.MobEffectApplyEvent
import net.neoforged.neoforge.event.entity.living.MobEffectEvent.Applicable.Result
import cn.coostack.cooparticlesapi.event.events.entity.living.MobEffectAddingEvent
import cn.coostack.cooparticlesapi.event.events.entity.living.MobEffectExpiredEvent
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.event.entity.living.MobEffectEvent

/** 原生合并前和到期前回调。 */
@EventBusSubscriber
object NeoMobEffectEvents {
    @JvmStatic @SubscribeEvent
    fun remove(event: MobEffectEvent.Remove) {
        val check = MobEffectRemoveEvent(event.entity, event.effect, event.cure?.name(), event.effectInstance)
        if (CooEventBus.call(check).isCancelled) event.isCanceled = true
    }

    @JvmStatic @SubscribeEvent
    fun applicable(event: MobEffectEvent.Applicable) {
        val check = MobEffectApplyEvent(event.entity, event.effectInstance ?: return, event.effectSource)
        check.result = when (event.result) {
            Result.DEFAULT -> null
            Result.APPLY -> true
            Result.DO_NOT_APPLY -> false
        }
        event.result = when (CooEventBus.call(check).result) {
            null -> Result.DEFAULT
            true -> Result.APPLY
            false -> Result.DO_NOT_APPLY
        }
    }

    @JvmStatic @SubscribeEvent
    fun adding(event: MobEffectEvent.Added) {
        CooEventBus.call(MobEffectAddingEvent(event.entity, event.oldEffectInstance, event.effectInstance ?: return, event.effectSource))
    }

    @JvmStatic @SubscribeEvent
    fun expired(event: MobEffectEvent.Expired) {
        if (CooEventBus.call(MobEffectExpiredEvent(event.entity, event.effectInstance ?: return)).isCancelled) event.isCanceled = true
    }
}
