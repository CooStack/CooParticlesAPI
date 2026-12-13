package cn.coostack.cooparticlesapi.event.events.client

import cn.coostack.cooparticlesapi.event.api.EventCancelable
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics

/**
 * 聊天栏绘制前。取消将跳过本次原版处理。
 *
 * @param client 当前客户端。
 * @property graphics 仅在本次绘制中有效的上下文。
 * @property tick 界面时刻。
 * @property mouseX 界面鼠标横坐标。
 * @property mouseY 界面鼠标纵坐标。
 * @property focused 是否聚焦。
 */
class ClientChatRenderPreEvent(
    client: Minecraft,
    val graphics: GuiGraphics,
    val tick: Int,
    val mouseX: Int,
    val mouseY: Int,
    val focused: Boolean
) : ClientEvent(client), EventCancelable {
    override var isCancelled = false
}
