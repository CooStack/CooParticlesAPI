package cn.coostack.cooparticlesapi.listener.client

import cn.coostack.cooparticlesapi.CooParticlesConstants
import cn.coostack.cooparticlesapi.event.CooEventBus
import cn.coostack.cooparticlesapi.event.events.client.ToastAddEvent
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.ToastAddEvent as NativeToast

/** 只订阅原生客户端通知事件。 */
@EventBusSubscriber(modid = CooParticlesConstants.MOD_ID, value = [Dist.CLIENT])
object ToastListener {
    @JvmStatic
    @SubscribeEvent
    fun add(event: NativeToast) {
        if (CooEventBus.call(ToastAddEvent(event.toast)).isCancelled) event.isCanceled = true
    }
}
