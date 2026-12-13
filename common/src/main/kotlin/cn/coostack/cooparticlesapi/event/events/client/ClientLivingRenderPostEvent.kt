package cn.coostack.cooparticlesapi.event.events.client

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.world.entity.LivingEntity

/**
 * 生物基础渲染器绘制正常返回后。
 *
 * @param client 当前客户端。
 * @property entity 被绘制的生物。
 * @property yaw 旋转角度。
 * @property partialTick 帧插值。
 * @property poses 本次绘制的姿态栈。
 * @property buffers 本次绘制的缓冲源。
 * @property light 打包光照值。
 */
class ClientLivingRenderPostEvent(
    client: Minecraft,
    val entity: LivingEntity,
    val yaw: Float,
    val partialTick: Float,
    val poses: PoseStack,
    val buffers: MultiBufferSource,
    val light: Int
) : ClientEvent(client)
