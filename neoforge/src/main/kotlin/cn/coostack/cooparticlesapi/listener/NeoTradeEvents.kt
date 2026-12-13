package cn.coostack.cooparticlesapi.listener

import cn.coostack.cooparticlesapi.event.CooEventBus
import cn.coostack.cooparticlesapi.event.events.world.VillagerTradesEvent
import cn.coostack.cooparticlesapi.event.events.world.WandererTradesEvent
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.event.village.VillagerTradesEvent as NativeVillager
import net.neoforged.neoforge.event.village.WandererTradesEvent as NativeWanderer

/** 在原生重载阶段直接共享交易候选池。 */
@EventBusSubscriber
object NeoTradeEvents {
    @JvmStatic @SubscribeEvent
    fun villager(event: NativeVillager) {
        CooEventBus.call(VillagerTradesEvent(event.type, event.trades, event.registryAccess))
    }

    @JvmStatic @SubscribeEvent
    fun wanderer(event: NativeWanderer) {
        CooEventBus.call(WandererTradesEvent(event.genericTrades, event.rareTrades, event.registryAccess))
    }
}
