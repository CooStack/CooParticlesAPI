package cn.coostack.cooparticlesapi.listener;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.world.ChunkDataLoadEvent;
import cn.coostack.cooparticlesapi.event.events.world.ChunkDataSaveEvent;
import cn.coostack.cooparticlesapi.event.events.world.ChunkTicketLevelUpdatedEvent;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.ChunkDataEvent;

/** 保持原生区块读写线程及根标签身份，不在异步加载时索取世界。 */
@EventBusSubscriber
public final class NeoChunkDataBridge {
    /** 仅供平台静态订阅。 */
    private NeoChunkDataBridge() {}

    /** 原型区块可能未绑定世界，仍需派发。 */
    @SubscribeEvent
    public static void load(ChunkDataEvent.Load event) {
        CooEventBus.call(new ChunkDataLoadEvent((ServerLevel) event.getLevel(), event.getChunk(), event.getData(), event.getType()));
    }

    @SubscribeEvent
    public static void save(ChunkDataEvent.Save event) {
        if (event.getLevel() instanceof ServerLevel world) {
            CooEventBus.call(new ChunkDataSaveEvent(world, event.getChunk(), event.getData()));
        }
    }

    @SubscribeEvent
    public static void ticket(net.neoforged.neoforge.event.level.ChunkTicketLevelUpdatedEvent event) {
        CooEventBus.call(new ChunkTicketLevelUpdatedEvent(event.getLevel(), event.getChunkPos(),
                event.getOldTicketLevel(), event.getNewTicketLevel(), event.getChunkHolder()));
    }
}
