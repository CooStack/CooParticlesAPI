package cn.coostack.cooparticlesapi.event.events.client

import cn.coostack.cooparticlesapi.event.api.CooEvent
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.renderer.RenderType
import net.minecraft.core.BlockPos
import net.minecraft.world.level.BlockAndTintGetter
import net.minecraft.world.level.Level
import java.util.function.Function

/**
 * 为本次区段重建追加几何。主线程收集绘制函数，在编译线程执行。
 * 监听器应在收集阶段读取世界数据，绘制阶段只使用区段快照，不保存缓冲区引用。
 */
class ClientAddSectionGeometryEvent(val sectionOrigin: BlockPos, val level: Level) : CooEvent() {
    val renderers = mutableListOf<Renderer>()

    fun interface Renderer {
        fun render(context: Context)
    }

    /** 区段编译线程的绘制上下文。只允许请求原版区段图层。 */
    class Context(
        val region: BlockAndTintGetter,
        val poseStack: PoseStack,
        private val buffer: Function<RenderType, VertexConsumer>
    ) {
        fun getOrCreateChunkBuffer(layer: RenderType): VertexConsumer = buffer.apply(layer)
    }
}
