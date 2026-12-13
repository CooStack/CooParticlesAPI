package cn.coostack.cooparticlesapi.event.events.client

import net.minecraft.client.DeltaTracker
import net.minecraft.client.Minecraft

/**
 * 世界绘制正常返回后。
 *
 * @param client 当前客户端。
 * @property delta 当前帧时间信息。
 */
class ClientLevelRenderPostEvent(
    client: Minecraft,
    val delta: DeltaTracker
) : ClientEvent(client)
