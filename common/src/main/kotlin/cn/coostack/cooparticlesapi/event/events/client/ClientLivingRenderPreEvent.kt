package cn.coostack.cooparticlesapi.event.events.client

import cn.coostack.cooparticlesapi.event.api.EventCancelable
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.world.entity.LivingEntity

/**
 * 生物基础渲染器绘制前。取消将跳过本次原版处理。
 *
 * @param client 当前客户端。
 * @property entity 被绘制的生物。
 * @property yaw 旋转角度。
 * @property partialTick 帧插值。
 * @property poses 本次绘制的姿态栈。
 * @property buffers 本次绘制的缓冲源。
 * @property light 打包光照值。
 */
class ClientLivingRenderPreEvent(
    client: Minecraft,
    val entity: LivingEntity,
    val yaw: Float,
    val partialTick: Float,
    val poses: PoseStack,
    val buffers: MultiBufferSource,
    val light: Int
) : ClientEvent(client), EventCancelable {
    override var isCancelled = false
}
