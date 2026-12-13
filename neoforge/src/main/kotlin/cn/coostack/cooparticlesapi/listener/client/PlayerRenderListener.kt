package cn.coostack.cooparticlesapi.listener.client

import cn.coostack.cooparticlesapi.CooParticlesConstants
import cn.coostack.cooparticlesapi.event.CooEventBus
import cn.coostack.cooparticlesapi.event.events.client.RenderPlayerEvent
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.RenderPlayerEvent as NativeRender

/** 玩家层级只转发原生通知，生物绘制仍由原有回调处理。 */
@EventBusSubscriber(modid = CooParticlesConstants.MOD_ID, value = [Dist.CLIENT])
object PlayerRenderListener {
    @JvmStatic
    @SubscribeEvent
    fun pre(event: NativeRender.Pre) {
        val pre = RenderPlayerEvent.Pre(event.entity, event.renderer, event.partialTick, event.poseStack, event.multiBufferSource, event.packedLight)
        if (CooEventBus.call(pre).isCancelled) event.isCanceled = true
    }

    @JvmStatic
    @SubscribeEvent
    fun post(event: NativeRender.Post) {
        CooEventBus.call(RenderPlayerEvent.Post(event.entity, event.renderer, event.partialTick, event.poseStack, event.multiBufferSource, event.packedLight))
    }
}
