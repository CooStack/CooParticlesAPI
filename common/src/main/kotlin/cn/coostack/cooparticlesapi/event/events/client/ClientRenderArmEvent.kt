package cn.coostack.cooparticlesapi.event.events.client

import cn.coostack.cooparticlesapi.event.api.CooEvent
import cn.coostack.cooparticlesapi.event.api.EventCancelable
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.player.AbstractClientPlayer
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.world.entity.HumanoidArm

/** 第一人称绘制手臂模型前触发，取消只跳过对应手臂和衣袖。 */
class ClientRenderArmEvent(
    val poseStack: PoseStack,
    val multiBufferSource: MultiBufferSource,
    val packedLight: Int,
    val player: AbstractClientPlayer,
    val arm: HumanoidArm
) : CooEvent(), EventCancelable {
    override var isCancelled = false
}
