package cn.coostack.cooparticlesapi.event.events.client

import cn.coostack.cooparticlesapi.event.api.CooEvent
import cn.coostack.cooparticlesapi.event.api.EventCancelable
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.entity.player.PlayerRenderer
import net.minecraft.world.entity.player.Player

/**
 * 玩家模型绘制，包围原版生物渲染调用。
 * @property entity 当前玩家。
 * @property renderer 当前玩家渲染器。
 * @property partialTick 帧插值。
 * @property poseStack 当前姿态栈。
 * @property multiBufferSource 绘制缓冲源。
 * @property packedLight 打包光照值。
 */
sealed class RenderPlayerEvent(
    val entity: Player, val renderer: PlayerRenderer, val partialTick: Float,
    val poseStack: PoseStack, val multiBufferSource: MultiBufferSource, val packedLight: Int
) : CooEvent() {
    /** 取消后跳过模型与本次后置通知。 */
    class Pre(player: Player, renderer: PlayerRenderer, delta: Float, poses: PoseStack, buffers: MultiBufferSource, light: Int) :
        RenderPlayerEvent(player, renderer, delta, poses, buffers, light), EventCancelable {
        override var isCancelled = false
    }

    /** 玩家绘制正常返回后派发。 */
    class Post(player: Player, renderer: PlayerRenderer, delta: Float, poses: PoseStack, buffers: MultiBufferSource, light: Int) :
        RenderPlayerEvent(player, renderer, delta, poses, buffers, light)
}
