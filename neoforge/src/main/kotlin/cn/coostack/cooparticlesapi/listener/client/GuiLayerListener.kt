package cn.coostack.cooparticlesapi.listener.client

import cn.coostack.cooparticlesapi.CooParticlesConstants
import cn.coostack.cooparticlesapi.event.CooEventBus
import cn.coostack.cooparticlesapi.event.events.client.CustomizeGuiOverlayEvent.BossEventProgress
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent.BossEventProgress as NativeBoss
import cn.coostack.cooparticlesapi.event.events.client.RenderGuiLayerEvent
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent as NativeLayer

/** 让原生图层管理器负责跳过取消层及其后置事件。 */
@EventBusSubscriber(modid = CooParticlesConstants.MOD_ID, value = [Dist.CLIENT])
object GuiLayerListener {
    @JvmStatic
    @SubscribeEvent
    fun boss(native: NativeBoss) {
        val event = CooEventBus.call(BossEventProgress(native.window, native.guiGraphics, native.partialTick,
            native.bossEvent, native.x, native.y, native.increment))
        native.increment = event.increment
        if (event.isCancelled) native.isCanceled = true
    }

    @JvmStatic
    @SubscribeEvent
    fun pre(event: NativeLayer.Pre) {
        if (CooEventBus.call(RenderGuiLayerEvent.Pre(event.guiGraphics, event.partialTick, event.name, event.layer)).isCancelled) {
            event.isCanceled = true
        }
    }

    @JvmStatic
    @SubscribeEvent
    fun post(event: NativeLayer.Post) {
        CooEventBus.call(RenderGuiLayerEvent.Post(event.guiGraphics, event.partialTick, event.name, event.layer))
    }
}
