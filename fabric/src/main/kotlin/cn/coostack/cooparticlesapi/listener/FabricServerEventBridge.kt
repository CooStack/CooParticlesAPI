package cn.coostack.cooparticlesapi.listener

import cn.coostack.cooparticlesapi.event.CooEventBus
import cn.coostack.cooparticlesapi.event.events.server.ServerAboutToStartEvent
import cn.coostack.cooparticlesapi.event.events.server.ServerStartedEvent
import cn.coostack.cooparticlesapi.event.events.server.ServerStoppingEvent
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents

/** 使用 Fabric 的生命周期回调，世界加载完成的中间阶段由独立注入补齐。 */
object FabricServerEventBridge {
    /** 在模组初始化期间注册一次，放在已有服务器初始化回调之后。 */
    fun register() {
        ServerLifecycleEvents.SERVER_STARTING.register { CooEventBus.call(ServerAboutToStartEvent(it)) }
        ServerLifecycleEvents.SERVER_STARTED.register { CooEventBus.call(ServerStartedEvent(it)) }
        ServerLifecycleEvents.SERVER_STOPPING.register { CooEventBus.call(ServerStoppingEvent(it)) }
    }
}
