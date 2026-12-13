package cn.coostack.cooparticlesapi.event.events.client

import cn.coostack.cooparticlesapi.event.api.EventCancelable
import com.mojang.blaze3d.shaders.FogShape
import net.minecraft.client.Camera
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.FogRenderer
import net.minecraft.world.level.material.FogType

/**
 * 客户端视口计算，包含现有的 [ClientComputeFovEvent]。
 * @param client 当前客户端。
 * @property camera 本次计算的相机。
 * @property partialTick 帧插值。
 */
abstract class ClientViewportEvent(client: Minecraft, val camera: Camera, val partialTick: Float) : ClientEvent(client) {
    val renderer get() = client.gameRenderer

    /** 首次定位前的偏航、俯仰、横滚，单位为度。 */
    class ComputeCameraAngles(client: Minecraft, camera: Camera, partialTick: Float,
        var yaw: Float, var pitch: Float, var roll: Float
    ) : ClientViewportEvent(client, camera, partialTick)

    /** 清屏前的红、绿、蓝通道，通常在零到一之间。 */
    class ComputeFogColor(client: Minecraft, camera: Camera, partialTick: Float,
        var red: Float, var green: Float, var blue: Float
    ) : ClientViewportEvent(client, camera, partialTick)

    /**
     * 取消后才写回自定义雾参数。
     * @property mode 天空或地形雾。
     * @property type 相机所在介质。
     * @property nearPlaneDistance 雾起点，单位为方块。
     * @property farPlaneDistance 雾终点，单位为方块。
     * @property fogShape 距离计算形状。
     */
    class RenderFog(client: Minecraft, camera: Camera, partialTick: Float,
        val mode: FogRenderer.FogMode, val type: FogType,
        var nearPlaneDistance: Float, var farPlaneDistance: Float, var fogShape: FogShape
    ) : ClientViewportEvent(client, camera, partialTick), EventCancelable {
        override var isCancelled = false
    }
}
