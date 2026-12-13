package cn.coostack.cooparticlesapi.listener.client

import cn.coostack.cooparticlesapi.CooParticlesConstants
import cn.coostack.cooparticlesapi.event.CooEventBus
import cn.coostack.cooparticlesapi.event.events.client.RenderNameTagEvent
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.RenderNameTagEvent as NativeTag
import net.neoforged.neoforge.common.util.TriState

/** 保留原生总线中先前监听器对文本与可见性的修改。 */
@EventBusSubscriber(modid = CooParticlesConstants.MOD_ID, value = [Dist.CLIENT])
object NameTagListener {
    @JvmStatic
    @SubscribeEvent
    fun render(native: NativeTag) {
        val event = RenderNameTagEvent(native.entity, native.originalContent, native.entityRenderer,
            native.poseStack, native.multiBufferSource, native.packedLight, native.partialTick)
        event.content = native.content
        event.canRender = when (native.canRender()) {
            TriState.TRUE -> true
            TriState.FALSE -> false
            else -> null
        }
        native.content = CooEventBus.call(event).content
        native.setCanRender(when (event.canRender) {
            true -> TriState.TRUE
            false -> TriState.FALSE
            null -> TriState.DEFAULT
        })
    }
}
