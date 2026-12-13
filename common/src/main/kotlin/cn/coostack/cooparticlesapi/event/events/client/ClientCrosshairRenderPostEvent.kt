package cn.coostack.cooparticlesapi.event.events.client

import net.minecraft.client.DeltaTracker
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics

/**
 * 准星绘制正常返回后。
 *
 * @param client 当前客户端。
 * @property graphics 仅在本次绘制中有效的上下文。
 * @property delta 当前帧时间信息。
 */
class ClientCrosshairRenderPostEvent(
    client: Minecraft,
    val graphics: GuiGraphics,
    val delta: DeltaTracker
) : ClientEvent(client)
