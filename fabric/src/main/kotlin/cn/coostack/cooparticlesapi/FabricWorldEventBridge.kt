package cn.coostack.cooparticlesapi

import cn.coostack.cooparticlesapi.event.CooEventBus
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents
import cn.coostack.cooparticlesapi.event.events.world.ChunkLoadEvent
import cn.coostack.cooparticlesapi.event.events.world.ChunkUnloadEvent
import cn.coostack.cooparticlesapi.event.events.world.server.ServerWorldLoadEvent
import cn.coostack.cooparticlesapi.event.events.world.server.ServerWorldUnloadEvent
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents

/** 在模组初始化时注册一次服务端世界和区块回调。 */
internal object FabricWorldEventBridge {
    /** 使用平台原生加载与卸载时机，不额外请求区块。 */
    fun register() {
        ServerLifecycleEvents.SERVER_STARTED.register { FabricTradeEvents.reload(it.registryAccess()) }
        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register { server, _, success ->
            if (success) FabricTradeEvents.reload(server.registryAccess())
        }
        ServerLifecycleEvents.SERVER_STOPPED.register { FabricTradeEvents.restore() }
        ServerWorldEvents.LOAD.register { _, world -> CooEventBus.call(ServerWorldLoadEvent(world)) }
        ServerWorldEvents.UNLOAD.register { _, world -> CooEventBus.call(ServerWorldUnloadEvent(world)) }
        ServerChunkEvents.CHUNK_LOAD.register { world, chunk -> CooEventBus.call(ChunkLoadEvent(world, chunk, null)) }
        ServerChunkEvents.CHUNK_UNLOAD.register { world, chunk -> CooEventBus.call(ChunkUnloadEvent(world, chunk)) }
    }
}
