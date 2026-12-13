package cn.coostack.cooparticlesapi.event.events.client

import cn.coostack.cooparticlesapi.event.api.CooEvent
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.network.chat.Component
import net.minecraft.world.entity.Entity

/**
 * 客户端判定实体名称可见性前触发，不修改实体数据。
 * @property entity 本次绘制的实体。
 * @property originalContent 原始显示名称。
 * @property entityRenderer 实际渲染器。
 * @property poseStack 当前姿态栈。
 * @property multiBufferSource 绘制缓冲源。
 * @property packedLight 打包光照值。
 * @property partialTick 帧插值。
 */
class RenderNameTagEvent(
    val entity: Entity, val originalContent: Component, val entityRenderer: EntityRenderer<*>,
    val poseStack: PoseStack, val multiBufferSource: MultiBufferSource, val packedLight: Int, val partialTick: Float
) : CooEvent() {
    /** 本次绘制使用的文本。 */
    var content = originalContent

    /** 空值沿用原版，真或假分别强制进入或跳过名称绘制。 */
    var canRender: Boolean? = null
}
