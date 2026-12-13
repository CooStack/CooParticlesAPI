package cn.coostack.cooparticlesapi.event.events.client

import net.minecraft.client.Camera
import net.minecraft.client.Minecraft

/**
 * 计算摄像机视场角后。
 *
 * @param client 当前客户端。
 * @property camera 当前摄像机。
 * @property partialTick 帧插值。
 * @property useSetting 是否应用用户视场设置。
 * @property fov 最终视场角，单位为度，可在回调中修改。
 */
class ClientComputeFovEvent(
    client: Minecraft,
    camera: Camera,
    partialTick: Float,
    val useSetting: Boolean,
    var fov: Double
) : ClientViewportEvent(client, camera, partialTick)
