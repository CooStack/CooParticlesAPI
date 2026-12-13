package cn.coostack.cooparticlesapi.event.events.client

import cn.coostack.cooparticlesapi.event.api.EventCancelable
import net.minecraft.client.DeltaTracker
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics

/**
 * 准星绘制前。取消将跳过本次原版处理。
 *
 * @param client 当前客户端。
 * @property graphics 仅在本次绘制中有效的上下文。
 * @property delta 当前帧时间信息。
 */
class ClientCrosshairRenderPreEvent(
    client: Minecraft,
    val graphics: GuiGraphics,
    val delta: DeltaTracker
) : ClientEvent(client), EventCancelable {
    override var isCancelled = false
}
