package cn.coostack.cooparticlesapi.listener;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.block.FarmlandTrampleEvent;
import cn.coostack.cooparticlesapi.event.events.block.NeighborNotifyEvent;
import cn.coostack.cooparticlesapi.event.events.block.PistonPostEvent;
import cn.coostack.cooparticlesapi.event.events.block.PistonPreEvent;
import cn.coostack.cooparticlesapi.event.events.world.ChunkLoadEvent;
import cn.coostack.cooparticlesapi.event.events.world.ChunkSentEvent;
import cn.coostack.cooparticlesapi.event.events.world.ChunkUnloadEvent;
import cn.coostack.cooparticlesapi.event.events.world.ChunkUnwatchEvent;
import cn.coostack.cooparticlesapi.event.events.world.ExplosionDetonateEvent;
import cn.coostack.cooparticlesapi.event.events.world.ExplosionStartEvent;
import cn.coostack.cooparticlesapi.event.events.world.server.CreateSpawnPositionEvent;
import cn.coostack.cooparticlesapi.event.events.world.server.ServerWorldLoadEvent;
import cn.coostack.cooparticlesapi.event.events.world.server.ServerWorldSaveEvent;
import cn.coostack.cooparticlesapi.event.events.world.server.ServerWorldUnloadEvent;
import cn.coostack.cooparticlesapi.event.events.world.server.SleepFinishedTimeEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.level.ChunkWatchEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.level.PistonEvent;

/** 原生游戏总线在触发线程同步转发世界事件，保留平台已有的取消结果。 */
@EventBusSubscriber
public final class NeoWorldEventBridge {
    /** 仅由平台调用静态订阅方法。 */
    private NeoWorldEventBridge() {}

    @SubscribeEvent
    public static void load(LevelEvent.Load event) {
        if (event.getLevel() instanceof ServerLevel world) CooEventBus.call(new ServerWorldLoadEvent(world));
    }

    @SubscribeEvent
    public static void unload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel world) CooEventBus.call(new ServerWorldUnloadEvent(world));
    }

    @SubscribeEvent
    public static void save(LevelEvent.Save event) {
        if (event.getLevel() instanceof ServerLevel world) CooEventBus.call(new ServerWorldSaveEvent(world));
    }

    @SubscribeEvent
    public static void spawn(LevelEvent.CreateSpawnPosition event) {
        if (event.getLevel() instanceof ServerLevel world &&
                CooEventBus.call(new CreateSpawnPositionEvent(world, event.getSettings())).isCancelled()) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void wake(net.neoforged.neoforge.event.level.SleepFinishedTimeEvent event) {
        if (event.getLevel() instanceof ServerLevel world) {
            event.setTimeAddition(CooEventBus.call(new SleepFinishedTimeEvent(world, event.getNewTime())).getNewTime());
        }
    }

    @SubscribeEvent
    public static void loadChunk(ChunkEvent.Load event) {
        if (event.getLevel() instanceof Level world && event.getChunk() instanceof LevelChunk chunk) {
            CooEventBus.call(new ChunkLoadEvent(world, chunk, event.isNewChunk()));
        }
    }

    @SubscribeEvent
    public static void unloadChunk(ChunkEvent.Unload event) {
        if (event.getLevel() instanceof Level world && event.getChunk() instanceof LevelChunk chunk) {
            CooEventBus.call(new ChunkUnloadEvent(world, chunk));
        }
    }

    @SubscribeEvent
    public static void watch(ChunkWatchEvent.Watch event) {
        CooEventBus.call(new cn.coostack.cooparticlesapi.event.events.world.ChunkWatchEvent(
                event.getPlayer(), event.getLevel(), event.getChunk()));
    }

    @SubscribeEvent
    public static void sent(ChunkWatchEvent.Sent event) {
        CooEventBus.call(new ChunkSentEvent(event.getPlayer(), event.getLevel(), event.getChunk()));
    }

    @SubscribeEvent
    public static void unwatch(ChunkWatchEvent.UnWatch event) {
        CooEventBus.call(new ChunkUnwatchEvent(event.getPlayer(), event.getLevel(), event.getPos()));
    }

    @SubscribeEvent
    public static void start(ExplosionEvent.Start event) {
        if (CooEventBus.call(new ExplosionStartEvent(event.getLevel(), event.getExplosion())).isCancelled()) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void detonate(ExplosionEvent.Detonate event) {
        CooEventBus.call(new ExplosionDetonateEvent(event.getLevel(), event.getExplosion(),
                event.getAffectedEntities(), event.getAffectedBlocks()));
    }

    @SubscribeEvent
    public static void pistonPre(PistonEvent.Pre event) {
        if (event.getLevel() instanceof Level world && CooEventBus.call(new PistonPreEvent(world,
                event.getPos(), event.getDirection(), event.getPistonMoveType().isExtend)).isCancelled()) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void pistonPost(PistonEvent.Post event) {
        if (event.getLevel() instanceof Level world) {
            CooEventBus.call(new PistonPostEvent(world, event.getPos(), event.getDirection(), event.getPistonMoveType().isExtend));
        }
    }

    @SubscribeEvent
    public static void trample(BlockEvent.FarmlandTrampleEvent event) {
        if (event.getLevel() instanceof Level world && CooEventBus.call(new FarmlandTrampleEvent(world,
                event.getPos(), event.getEntity(), event.getFallDistance())).isCancelled()) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void notifyNeighbors(BlockEvent.NeighborNotifyEvent event) {
        if (event.getLevel() instanceof Level world && CooEventBus.call(new NeighborNotifyEvent(world,
                event.getPos(), event.getNotifiedSides(), event.getForceRedstoneUpdate())).isCancelled()) {
            event.setCanceled(true);
        }
    }
}
