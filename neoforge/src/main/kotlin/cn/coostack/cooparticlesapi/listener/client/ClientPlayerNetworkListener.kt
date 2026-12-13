package cn.coostack.cooparticlesapi.listener.client

import cn.coostack.cooparticlesapi.CooParticlesConstants
import cn.coostack.cooparticlesapi.event.CooEventBus
import cn.coostack.cooparticlesapi.event.events.client.ClientPlayerNetworkEvent
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent as NativeNetwork

/** 仅订阅具体类型，保留原生退出事件的可空上下文。 */
@EventBusSubscriber(modid = CooParticlesConstants.MOD_ID, value = [Dist.CLIENT])
object ClientPlayerNetworkListener {
    @JvmStatic
    @SubscribeEvent
    fun login(event: NativeNetwork.LoggingIn) {
        CooEventBus.call(ClientPlayerNetworkEvent.LoggingIn(event.multiPlayerGameMode, event.player, event.connection))
    }

    @JvmStatic
    @SubscribeEvent
    fun logout(event: NativeNetwork.LoggingOut) {
        CooEventBus.call(ClientPlayerNetworkEvent.LoggingOut(event.multiPlayerGameMode, event.player, event.connection))
    }

    @JvmStatic
    @SubscribeEvent
    fun respawn(event: NativeNetwork.Clone) {
        CooEventBus.call(ClientPlayerNetworkEvent.Clone(event.multiPlayerGameMode, event.oldPlayer, event.newPlayer, event.connection))
    }
}
