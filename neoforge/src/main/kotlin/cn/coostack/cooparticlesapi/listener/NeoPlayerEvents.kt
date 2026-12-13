package cn.coostack.cooparticlesapi.listener

import cn.coostack.cooparticlesapi.CooParticlesConstants
import cn.coostack.cooparticlesapi.event.CooEventBus
import cn.coostack.cooparticlesapi.event.events.entity.player.*
import cn.coostack.cooparticlesapi.event.events.item.ItemExpireEvent
import cn.coostack.cooparticlesapi.event.events.item.ItemTooltipEvent
import net.minecraft.world.InteractionResult
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.common.util.TriState
import net.neoforged.neoforge.event.entity.item.ItemExpireEvent as NativeExpire
import net.neoforged.neoforge.event.entity.player.AdvancementEvent
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent
import net.neoforged.neoforge.event.entity.player.ClientInformationUpdatedEvent
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent as NativeTooltip
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent
import net.neoforged.neoforge.event.entity.player.PlayerEvent as NativePlayer
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent
import net.neoforged.neoforge.event.entity.player.PlayerSetSpawnEvent as NativeSpawn
import net.neoforged.neoforge.event.entity.player.PlayerWakeUpEvent as NativeWake
import net.neoforged.neoforge.event.entity.player.PlayerXpEvent
import net.neoforged.neoforge.event.entity.player.TradeWithVillagerEvent
import net.neoforged.neoforge.event.tick.PlayerTickEvent

/** 在原生事件线程同步转发，保留先前监听器对可变参数的修改。 */
@EventBusSubscriber(modid = CooParticlesConstants.MOD_ID)
object NeoPlayerEvents {
    @SubscribeEvent @JvmStatic
    fun beforeTick(e: PlayerTickEvent.Pre) {
        CooEventBus.call(PlayerPreTickEvent(e.entity))
    }

    @SubscribeEvent @JvmStatic
    fun afterTick(e: PlayerTickEvent.Post) {
        CooEventBus.call(PlayerPostTickEvent(e.entity))
    }

    @SubscribeEvent @JvmStatic
    fun attack(e: AttackEntityEvent) {
        if (CooEventBus.call(PlayerAttackEntityEvent(e.entity, e.target)).isCancelled) e.isCanceled = true
    }

    @SubscribeEvent @JvmStatic
    fun attackBlock(e: PlayerInteractEvent.LeftClickBlock) {
        if (e.action != PlayerInteractEvent.LeftClickBlock.Action.START) return
        if (CooEventBus.call(PlayerAttackBlockEvent(e.entity, e.pos, e.face)).isCancelled) e.isCanceled = true
    }

    @SubscribeEvent @JvmStatic
    fun use(e: PlayerInteractEvent.RightClickItem) {
        val result = CooEventBus.call(PlayerUseItemEvent(e.entity, e.hand)).result
        if (result == InteractionResult.PASS) return
        e.cancellationResult = result
        e.isCanceled = true
    }

    @SubscribeEvent @JvmStatic
    fun clone(e: NativePlayer.Clone) {
        CooEventBus.call(PlayerCloneEvent(e.entity, e.original, e.isWasDeath))
    }

    @SubscribeEvent @JvmStatic
    fun dimension(e: NativePlayer.PlayerChangedDimensionEvent) {
        CooEventBus.call(PlayerChangedDimensionEvent(e.entity, e.from, e.to))
    }

    @SubscribeEvent @JvmStatic
    fun startTracking(e: NativePlayer.StartTracking) {
        CooEventBus.call(PlayerStartTrackingEvent(e.entity, e.target))
    }

    @SubscribeEvent @JvmStatic
    fun stopTracking(e: NativePlayer.StopTracking) {
        CooEventBus.call(PlayerStopTrackingEvent(e.entity, e.target))
    }

    @SubscribeEvent @JvmStatic
    fun open(e: PlayerContainerEvent.Open) {
        CooEventBus.call(PlayerContainerOpenEvent(e.entity, e.container))
    }

    @SubscribeEvent @JvmStatic
    fun close(e: PlayerContainerEvent.Close) {
        CooEventBus.call(PlayerContainerCloseEvent(e.entity, e.container))
    }

    @SubscribeEvent @JvmStatic
    fun wake(e: NativeWake) {
        CooEventBus.call(PlayerWakeUpEvent(e.entity, e.wakeImmediately(), e.updateLevel()))
    }

    @SubscribeEvent @JvmStatic
    fun xp(e: PlayerXpEvent.XpChange) {
        val change = CooEventBus.call(PlayerXpChangeEvent(e.entity, e.amount))
        if (change.isCancelled) e.isCanceled = true else e.amount = change.amount
    }

    @SubscribeEvent @JvmStatic
    fun level(e: PlayerXpEvent.LevelChange) {
        val change = CooEventBus.call(PlayerLevelChangeEvent(e.entity, e.levels))
        if (change.isCancelled) e.isCanceled = true else e.levels = change.levels
    }

    @SubscribeEvent @JvmStatic
    fun orb(e: PlayerXpEvent.PickupXp) {
        if (CooEventBus.call(PlayerPickupXpEvent(e.entity, e.orb)).isCancelled) e.isCanceled = true
    }

    @SubscribeEvent @JvmStatic
    fun spawn(e: NativeSpawn) {
        val event = PlayerSetSpawnEvent(e.entity, e.spawnLevel, e.newSpawn, e.isForced)
        if (CooEventBus.call(event).isCancelled) e.isCanceled = true
    }

    @SubscribeEvent @JvmStatic
    fun gameMode(e: NativePlayer.PlayerChangeGameModeEvent) {
        val change = CooEventBus.call(PlayerChangeGameModeEvent(e.entity, e.currentGameMode, e.newGameMode))
        if (change.isCancelled) e.isCanceled = true else e.newGameMode = change.newGameMode
    }

    @SubscribeEvent @JvmStatic
    fun speed(e: NativePlayer.BreakSpeed) {
        val event = PlayerBreakSpeedEvent(e.entity, e.state, e.originalSpeed)
        event.newSpeed = e.newSpeed
        if (CooEventBus.call(event).isCancelled) e.isCanceled = true else e.newSpeed = event.newSpeed
    }

    @SubscribeEvent @JvmStatic
    fun harvest(e: NativePlayer.HarvestCheck) {
        e.setCanHarvest(CooEventBus.call(PlayerHarvestCheckEvent(e.entity, e.targetBlock, e.canHarvest())).canHarvest)
    }

    @SubscribeEvent @JvmStatic
    fun craft(e: NativePlayer.ItemCraftedEvent) {
        CooEventBus.call(PlayerItemCraftedEvent(e.entity, e.crafting, e.inventory))
    }

    @SubscribeEvent @JvmStatic
    fun smelt(e: NativePlayer.ItemSmeltedEvent) {
        CooEventBus.call(PlayerItemSmeltedEvent(e.entity, e.smelting))
    }

    @SubscribeEvent @JvmStatic
    fun information(e: ClientInformationUpdatedEvent) {
        CooEventBus.call(PlayerClientInformationUpdatedEvent(e.entity, e.oldInformation, e.updatedInformation))
    }

    @SubscribeEvent @JvmStatic
    fun advancement(e: AdvancementEvent.AdvancementEarnEvent) {
        CooEventBus.call(PlayerAdvancementEarnEvent(e.entity, e.advancement))
    }

    @SubscribeEvent @JvmStatic
    fun trade(e: TradeWithVillagerEvent) {
        CooEventBus.call(PlayerTradeEvent(e.entity, e.merchantOffer, e.abstractVillager))
    }

    @SubscribeEvent @JvmStatic
    fun beforePickup(e: ItemEntityPickupEvent.Pre) {
        if (CooEventBus.call(PlayerItemPickupPreEvent(e.player, e.itemEntity)).isCancelled) e.setCanPickup(TriState.FALSE)
    }

    @SubscribeEvent @JvmStatic
    fun afterPickup(e: ItemEntityPickupEvent.Post) {
        CooEventBus.call(PlayerItemPickupPostEvent(e.player, e.itemEntity, e.originalStack))
    }

    @SubscribeEvent @JvmStatic
    fun tooltip(e: NativeTooltip) {
        CooEventBus.call(ItemTooltipEvent(e.entity, e.itemStack, e.context, e.flags, e.toolTip))
    }

    @SubscribeEvent @JvmStatic
    fun expire(e: NativeExpire) {
        e.extraLife = CooEventBus.call(ItemExpireEvent(e.entity, e.extraLife)).extraLife
    }
}
