package cn.coostack.cooparticlesapi.event.events.client

import cn.coostack.cooparticlesapi.event.api.CooEvent
import cn.coostack.cooparticlesapi.event.api.EventCancelable
import net.minecraft.client.DeltaTracker
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.LayeredDraw
import net.minecraft.resources.ResourceLocation

/**
 * 单个具名 HUD 层的绘制边界。
 * @property guiGraphics 当前帧绘制上下文。
 * @property partialTick 当前帧时间信息。
 * @property name 平台图层标识，原版独立层使用 Minecraft 命名空间。
 * @property layer 实际绘制回调，不应在监听器内再次调用。
 */
sealed class RenderGuiLayerEvent(
    val guiGraphics: GuiGraphics, val partialTick: DeltaTracker, val name: ResourceLocation, val layer: LayeredDraw.Layer
) : CooEvent() {
    /** 取消只跳过本层和本层的后置事件。 */
    class Pre(graphics: GuiGraphics, delta: DeltaTracker, name: ResourceLocation, layer: LayeredDraw.Layer) :
        RenderGuiLayerEvent(graphics, delta, name, layer), EventCancelable {
        override var isCancelled = false
    }

    /** 本层正常绘制返回后派发。 */
    class Post(graphics: GuiGraphics, delta: DeltaTracker, name: ResourceLocation, layer: LayeredDraw.Layer) :
        RenderGuiLayerEvent(graphics, delta, name, layer)
}
