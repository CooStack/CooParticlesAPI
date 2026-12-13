package cn.coostack.cooparticlesapi.listener.server

import cn.coostack.cooparticlesapi.CooParticlesConstants
import cn.coostack.cooparticlesapi.event.CooEventBus
import cn.coostack.cooparticlesapi.event.events.entity.player.ItemStackedOnOtherEvent
import cn.coostack.cooparticlesapi.event.events.entity.player.PlayerBrewedPotionEvent
import cn.coostack.cooparticlesapi.event.events.entity.player.StatAwardEvent
import cn.coostack.cooparticlesapi.event.events.item.PotionBrewEvent
import cn.coostack.cooparticlesapi.event.events.server.DifficultyChangeEvent
import cn.coostack.cooparticlesapi.event.events.server.GameShuttingDownEvent
import cn.coostack.cooparticlesapi.event.events.server.OnDatapackSyncEvent
import cn.coostack.cooparticlesapi.event.events.server.TagsUpdatedEvent
import net.neoforged.neoforge.event.TagsUpdatedEvent as NativeTags
import cn.coostack.cooparticlesapi.event.events.world.VanillaGameEvent
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.event.VanillaGameEvent as NativeVanillaGameEvent
import net.neoforged.neoforge.event.DifficultyChangeEvent as NativeDifficulty
import net.neoforged.neoforge.event.GameShuttingDownEvent as NativeShutdown
import net.neoforged.neoforge.event.OnDatapackSyncEvent as NativeSync
import net.neoforged.neoforge.event.ItemStackedOnOtherEvent as NativeStacked
import net.neoforged.neoforge.event.StatAwardEvent as NativeStat
import net.neoforged.neoforge.event.brewing.PlayerBrewedPotionEvent as NativeTake
import net.neoforged.neoforge.event.brewing.PotionBrewEvent as NativeBrew

@EventBusSubscriber(modid = CooParticlesConstants.MOD_ID)
object NeoVanillaGameEvents {
    @JvmStatic
    @SubscribeEvent
    fun tags(event: NativeTags) {
        CooEventBus.call(TagsUpdatedEvent(event.registryAccess,
            event.updateCause != NativeTags.UpdateCause.SERVER_DATA_LOAD, event.shouldUpdateStaticData()))
    }

    @JvmStatic
    @SubscribeEvent
    fun difficulty(event: NativeDifficulty) {
        CooEventBus.call(DifficultyChangeEvent(event.difficulty, event.oldDifficulty))
    }

    @JvmStatic
    @SubscribeEvent
    fun shutdown(event: NativeShutdown) {
        CooEventBus.call(GameShuttingDownEvent())
    }

    @JvmStatic
    @SubscribeEvent
    fun sync(event: NativeSync) {
        CooEventBus.call(OnDatapackSyncEvent(event.playerList, event.player))
    }

    @JvmStatic
    @SubscribeEvent
    fun stacked(event: NativeStacked) {
        val result = CooEventBus.call(ItemStackedOnOtherEvent(event.player, event.carriedItem, event.stackedOnItem,
            event.slot, event.clickAction, event.carriedSlotAccess))
        if (result.isCancelled) event.isCanceled = true
    }

    @JvmStatic
    @SubscribeEvent
    fun stat(event: NativeStat) {
        val result = CooEventBus.call(StatAwardEvent(event.entity, event.stat, event.value))
        event.stat = result.stat
        event.value = result.value
        if (result.isCancelled) event.isCanceled = true
    }

    @JvmStatic
    @SubscribeEvent
    fun take(event: NativeTake) {
        CooEventBus.call(PlayerBrewedPotionEvent(event.entity, event.stack))
    }

    @JvmStatic
    @SubscribeEvent
    fun brew(event: NativeBrew) {
        val items = MutableList(event.length) { event.getItem(it) }
        if (event is NativeBrew.Pre) {
            if (CooEventBus.call(PotionBrewEvent.Pre(items)).isCancelled) event.isCanceled = true
        } else {
            CooEventBus.call(PotionBrewEvent.Post(items))
        }
        items.forEachIndexed { index, stack -> event.setItem(index, stack) }
    }

    @JvmStatic
    @SubscribeEvent
    fun gameEvent(event: NativeVanillaGameEvent) {
        val result = CooEventBus.call(VanillaGameEvent(event.level, event.vanillaEvent, event.eventPosition, event.context))
        if (result.isCancelled) event.isCanceled = true
    }
}
