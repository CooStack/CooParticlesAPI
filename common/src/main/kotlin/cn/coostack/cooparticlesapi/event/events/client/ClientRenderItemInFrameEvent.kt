package cn.coostack.cooparticlesapi.event.events.client

import cn.coostack.cooparticlesapi.event.api.CooEvent
import cn.coostack.cooparticlesapi.event.api.EventCancelable
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.entity.ItemFrameRenderer
import net.minecraft.world.entity.decoration.ItemFrame

/** 展示框已旋转至物品朝向。取消只隐藏内容，保留框体。 */
class ClientRenderItemInFrameEvent(
    val itemFrameEntity: ItemFrame,
    val renderer: ItemFrameRenderer<*>,
    val poseStack: PoseStack,
    val multiBufferSource: MultiBufferSource,
    val packedLight: Int
) : CooEvent(), EventCancelable {
    val itemStack get() = itemFrameEntity.item
    override var isCancelled = false
}
