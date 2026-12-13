package cn.coostack.cooparticlesapi.listener

import cn.coostack.cooparticlesapi.CooParticlesConstants
import cn.coostack.cooparticlesapi.event.CooEventBus
import cn.coostack.cooparticlesapi.event.events.entity.living.LivingEntityUseItemEvent
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent as NativeUse

/** 只监听具体阶段，原生钩子负责解释取消和时长，不重复执行物品逻辑。 */
@EventBusSubscriber(modid = CooParticlesConstants.MOD_ID)
object NeoLivingItemEvents {
    @JvmStatic @SubscribeEvent
    fun start(event: NativeUse.Start) {
        val result = CooEventBus.call(LivingEntityUseItemEvent.Start(event.entity, event.item, event.hand, event.duration))
        event.duration = result.duration
        if (result.isCancelled) event.isCanceled = true
    }

    @JvmStatic @SubscribeEvent
    fun tick(event: NativeUse.Tick) {
        val result = CooEventBus.call(LivingEntityUseItemEvent.Tick(event.entity, event.item, event.hand, event.duration))
        event.duration = result.duration
        if (result.isCancelled) event.isCanceled = true
    }

    @JvmStatic @SubscribeEvent
    fun stop(event: NativeUse.Stop) {
        val result = CooEventBus.call(LivingEntityUseItemEvent.Stop(event.entity, event.item, event.hand, event.duration))
        event.duration = result.duration
        if (result.isCancelled) event.isCanceled = true
    }

    @JvmStatic @SubscribeEvent
    fun finish(event: NativeUse.Finish) {
        val result = CooEventBus.call(LivingEntityUseItemEvent.Finish(event.entity, event.item, event.hand, event.duration, event.resultStack))
        event.duration = result.duration
        event.resultStack = result.resultStack
    }
}
