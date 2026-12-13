package cn.coostack.cooparticlesapi.event.events.client

import cn.coostack.cooparticlesapi.event.api.EventCancelable
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen

/**
 * 基础容器界面绘制前。取消将跳过本次原版处理。
 *
 * @param client 当前客户端。
 * @property screen 容器界面。
 * @property graphics 仅在本次绘制中有效的上下文。
 * @property mouseX 界面鼠标横坐标。
 * @property mouseY 界面鼠标纵坐标。
 * @property partialTick 帧插值。
 */
class ClientContainerRenderPreEvent(
    client: Minecraft,
    val screen: AbstractContainerScreen<*>,
    val graphics: GuiGraphics,
    val mouseX: Int,
    val mouseY: Int,
    val partialTick: Float
) : ClientEvent(client), EventCancelable {
    override var isCancelled = false
}
