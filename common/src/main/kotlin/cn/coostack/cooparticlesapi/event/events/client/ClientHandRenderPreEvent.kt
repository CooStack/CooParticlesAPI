package cn.coostack.cooparticlesapi.event.events.client

import cn.coostack.cooparticlesapi.event.api.EventCancelable
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.Minecraft
import net.minecraft.client.player.AbstractClientPlayer
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.world.InteractionHand
import net.minecraft.world.item.ItemStack

/**
 * 第一人称单手绘制前。取消将跳过本次原版处理。
 *
 * @param client 当前客户端。
 * @property player 当前玩家。
 * @property partialTick 帧插值。
 * @property pitch 俯仰角。
 * @property hand 绘制的手。
 * @property swing 挥动进度。
 * @property stack 手持物品。
 * @property equip 装备动画进度。
 * @property poses 本次绘制的姿态栈。
 * @property buffers 本次绘制的缓冲源。
 * @property light 打包光照值。
 */
class ClientHandRenderPreEvent(
    client: Minecraft,
    val player: AbstractClientPlayer,
    val partialTick: Float,
    val pitch: Float,
    val hand: InteractionHand,
    val swing: Float,
    val stack: ItemStack,
    val equip: Float,
    val poses: PoseStack,
    val buffers: MultiBufferSource,
    val light: Int
) : ClientEvent(client), EventCancelable {
    override var isCancelled = false
}
