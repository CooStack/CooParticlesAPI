package cn.coostack.cooparticlesapi.event.events.client

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen

/**
 * 容器悬浮提示绘制正常返回后。
 *
 * @param client 当前客户端。
 * @property screen 容器界面。
 * @property graphics 仅在本次绘制中有效的上下文。
 * @property mouseX 界面鼠标横坐标。
 * @property mouseY 界面鼠标纵坐标。
 */
class ClientContainerTooltipPostEvent(
    client: Minecraft,
    val screen: AbstractContainerScreen<*>,
    val graphics: GuiGraphics,
    val mouseX: Int,
    val mouseY: Int
) : ClientEvent(client)
