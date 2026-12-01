package cn.coostack.cooparticlesapi.listener

import cn.coostack.cooparticlesapi.blocks.temp.TemporaryBlockManager
import cn.coostack.cooparticlesapi.event.CooEventBus
import cn.coostack.cooparticlesapi.event.events.world.server.ServerWorldPostTickEvent
import cn.coostack.cooparticlesapi.event.events.world.server.ServerWorldPreTickEvent
import net.minecraft.server.level.ServerLevel
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.event.level.ChunkEvent
import net.neoforged.neoforge.event.tick.LevelTickEvent

@EventBusSubscriber
object WorldListener {
    /** 服务端区块卸载时标记对应的临时方块待恢复。 */
    @SubscribeEvent
    fun onChunkUnload(event: ChunkEvent.Unload) {
        val level = event.level as? ServerLevel ?: return
        TemporaryBlockManager.chunkUnloaded(level, event.chunk.pos)
    }

    @SubscribeEvent
    fun tickWorldPost(event: LevelTickEvent.Post) {
        if (event.level.isClientSide) return
        val level = event.level as ServerLevel
        val event = ServerWorldPostTickEvent(level, level.server)
        CooEventBus.call(event)
    }

    @SubscribeEvent
    fun tickWorldPre(event: LevelTickEvent.Pre) {
        if (event.level.isClientSide) return
        val level = event.level as ServerLevel
        val event = ServerWorldPreTickEvent(level, level.server)
        CooEventBus.call(event)
    }

}
