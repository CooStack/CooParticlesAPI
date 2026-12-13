package cn.coostack.cooparticlesapi.listener;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.block.BlockDropsEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/** 直接共享原生列表，由平台负责执行最终掉落。 */
@EventBusSubscriber
public final class NeoBlockDropsBridge {
    /** 只通过游戏总线调用。 */
    private NeoBlockDropsBridge() {}

    /** 不清除其他监听器已经设置的取消标志。 */
    @SubscribeEvent
    public static void drops(net.neoforged.neoforge.event.level.BlockDropsEvent nativeEvent) {
        BlockDropsEvent event = CooEventBus.call(new BlockDropsEvent(nativeEvent.getLevel(), nativeEvent.getPos(),
                nativeEvent.getState(), nativeEvent.getBlockEntity(), nativeEvent.getDrops(), nativeEvent.getBreaker(),
                nativeEvent.getTool(), nativeEvent.getDroppedExperience()));
        nativeEvent.setDroppedExperience(event.getDroppedExperience());
        if (event.isCancelled()) nativeEvent.setCanceled(true);
    }
}
