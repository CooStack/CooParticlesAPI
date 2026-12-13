package cn.coostack.cooparticlesapi.listener.client

import cn.coostack.cooparticlesapi.CooParticlesConstants
import cn.coostack.cooparticlesapi.event.CooEventBus
import cn.coostack.cooparticlesapi.event.events.client.RenderTooltipEvent
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.RenderTooltipEvent as NativeTooltip

/** 仅转发原生提示布局事件，避免重复处理物品文本。 */
@EventBusSubscriber(modid = CooParticlesConstants.MOD_ID, value = [Dist.CLIENT])
object TooltipListener {
    @JvmStatic
    @SubscribeEvent
    fun gather(native: NativeTooltip.GatherComponents) {
        val event = CooEventBus.call(RenderTooltipEvent.GatherComponents(
            native.itemStack, native.screenWidth, native.screenHeight, native.tooltipElements, native.maxWidth
        ))
        native.maxWidth = event.maxWidth
        if (event.isCancelled) native.isCanceled = true
    }

    @JvmStatic
    @SubscribeEvent
    fun color(native: NativeTooltip.Color) {
        val event = RenderTooltipEvent.Color(native.itemStack, native.graphics, native.x, native.y,
            native.font, native.components, native.originalBackgroundStart, native.originalBackgroundEnd,
            native.originalBorderStart, native.originalBorderEnd)
        event.backgroundStart = native.backgroundStart
        event.backgroundEnd = native.backgroundEnd
        event.borderStart = native.borderStart
        event.borderEnd = native.borderEnd
        CooEventBus.call(event)
        native.backgroundStart = event.backgroundStart
        native.backgroundEnd = event.backgroundEnd
        native.borderStart = event.borderStart
        native.borderEnd = event.borderEnd
    }

    @JvmStatic
    @SubscribeEvent
    fun pre(native: NativeTooltip.Pre) {
        val event = CooEventBus.call(RenderTooltipEvent.Pre(
            native.itemStack, native.graphics, native.x, native.y, native.screenWidth, native.screenHeight,
            native.font, native.components, native.tooltipPositioner
        ))
        if (event.isCancelled) {
            native.isCanceled = true
            return
        }
        native.x = event.x
        native.y = event.y
        native.font = event.font
    }
}
