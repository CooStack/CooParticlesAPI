package cn.coostack.cooparticlesapi.event.events.client

import net.minecraft.client.DeltaTracker
import net.minecraft.client.Minecraft

/**
 * 客户端帧绘制正常返回后。
 *
 * @param client 当前客户端。
 * @property delta 当前帧时间信息。
 * @property renderLevel 是否请求绘制世界。
 */
class ClientFrameRenderPostEvent(
    client: Minecraft,
    val delta: DeltaTracker,
    val renderLevel: Boolean
) : ClientEvent(client)
