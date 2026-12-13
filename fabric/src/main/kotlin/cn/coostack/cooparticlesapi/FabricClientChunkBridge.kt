package cn.coostack.cooparticlesapi

import cn.coostack.cooparticlesapi.event.CooEventBus
import cn.coostack.cooparticlesapi.event.events.world.ChunkLoadEvent
import cn.coostack.cooparticlesapi.event.events.world.ChunkUnloadEvent
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents

/** 只从客户端初始化入口加载，避免专用服务器解析客户端回调。 */
internal object FabricClientChunkBridge {
    /** 在客户端初始化时注册一次区块生命周期监听器。 */
    fun register() {
        ClientChunkEvents.CHUNK_LOAD.register { world, chunk -> CooEventBus.call(ChunkLoadEvent(world, chunk, null)) }
        ClientChunkEvents.CHUNK_UNLOAD.register { world, chunk -> CooEventBus.call(ChunkUnloadEvent(world, chunk)) }
    }
}
