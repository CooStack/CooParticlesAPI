package cn.coostack.cooparticlesapi.listener.client

import cn.coostack.cooparticlesapi.CooParticlesConstants
import cn.coostack.cooparticlesapi.event.CooEventBus
import cn.coostack.cooparticlesapi.event.events.client.ClientViewportEvent
import net.minecraft.client.Minecraft
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.ViewportEvent

/** 最终视场角沿用公共渲染器的返回值钩子，不重复转发。 */
@EventBusSubscriber(modid = CooParticlesConstants.MOD_ID, value = [Dist.CLIENT])
object ClientViewportListener {
    @JvmStatic
    @SubscribeEvent
    fun angles(e: ViewportEvent.ComputeCameraAngles) {
        val event = CooEventBus.call(ClientViewportEvent.ComputeCameraAngles(
            Minecraft.getInstance(), e.camera, e.partialTick.toFloat(), e.yaw, e.pitch, e.roll
        ))
        e.yaw = event.yaw
        e.pitch = event.pitch
        e.roll = event.roll
    }

    @JvmStatic
    @SubscribeEvent
    fun color(e: ViewportEvent.ComputeFogColor) {
        val event = CooEventBus.call(ClientViewportEvent.ComputeFogColor(
            Minecraft.getInstance(), e.camera, e.partialTick.toFloat(), e.red, e.green, e.blue
        ))
        e.red = event.red
        e.green = event.green
        e.blue = event.blue
    }

    @JvmStatic
    @SubscribeEvent
    fun fog(e: ViewportEvent.RenderFog) {
        val event = CooEventBus.call(ClientViewportEvent.RenderFog(
            Minecraft.getInstance(), e.camera, e.partialTick.toFloat(), e.mode, e.type,
            e.nearPlaneDistance, e.farPlaneDistance, e.fogShape
        ))
        if (!event.isCancelled) return
        e.nearPlaneDistance = event.nearPlaneDistance
        e.farPlaneDistance = event.farPlaneDistance
        e.fogShape = event.fogShape
        e.isCanceled = true
    }
}
