package cn.coostack.cooparticlesapi.event.events.client

import cn.coostack.cooparticlesapi.event.api.CooEvent
import cn.coostack.cooparticlesapi.event.api.EventCancelable
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.core.BlockPos
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.block.state.BlockState

/** 取消只抑制本次遮罩绘制，不改变玩家的燃烧、浸水或窒息状态。 */
class ClientRenderBlockScreenEffectEvent(
    val player: Player,
    val poseStack: PoseStack,
    val overlayType: OverlayType,
    val blockState: BlockState,
    val blockPos: BlockPos
) : CooEvent(), EventCancelable {
    /** 客户端屏幕遮罩类型。BLOCK 使用采样到的遮挡方块，WATER 和 FIRE 分别表示水下和着火效果，位置取玩家所在方块。 */
    enum class OverlayType { BLOCK, WATER, FIRE }

    override var isCancelled = false
}
