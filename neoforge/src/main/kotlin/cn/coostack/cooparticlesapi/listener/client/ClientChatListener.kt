package cn.coostack.cooparticlesapi.listener.client

import cn.coostack.cooparticlesapi.CooParticlesConstants
import cn.coostack.cooparticlesapi.event.CooEventBus
import cn.coostack.cooparticlesapi.event.events.client.ClientChatEvent
import cn.coostack.cooparticlesapi.event.events.client.ClientChatReceivedEvent
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.ClientChatEvent as NativeSend
import net.neoforged.neoforge.client.event.ClientChatReceivedEvent as NativeReceive

/** 只订阅原生接收父类，防止子类消息在两条订阅路径重复派发。 */
@EventBusSubscriber(modid = CooParticlesConstants.MOD_ID, value = [Dist.CLIENT])
object ClientChatListener {
    @SubscribeEvent
    @JvmStatic
    fun send(native: NativeSend) {
        val event = CooEventBus.call(ClientChatEvent(native.originalMessage, native.message))
        native.message = event.message
        if (event.isCancelled) native.isCanceled = true
    }

    @SubscribeEvent
    @JvmStatic
    fun receive(native: NativeReceive) {
        val event = when (native) {
            is NativeReceive.Player -> ClientChatReceivedEvent.Player(
                requireNotNull(native.boundChatType), native.message, native.playerChatMessage, native.sender
            )
            is NativeReceive.System -> ClientChatReceivedEvent.System(native.message, native.isOverlay)
            else -> ClientChatReceivedEvent(native.boundChatType, native.message, native.sender)
        }
        native.message = CooEventBus.call(event).message
        if (event.isCancelled) native.isCanceled = true
    }
}
