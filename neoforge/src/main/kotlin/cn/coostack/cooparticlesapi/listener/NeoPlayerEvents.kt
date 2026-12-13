package cn.coostack.cooparticlesapi.listener

import cn.coostack.cooparticlesapi.CooParticlesConstants
import cn.coostack.cooparticlesapi.event.CooEventBus
import cn.coostack.cooparticlesapi.event.events.entity.player.*
import cn.coostack.cooparticlesapi.event.events.item.ItemExpireEvent
import cn.coostack.cooparticlesapi.event.events.item.ItemTooltipEvent
import net.minecraft.world.InteractionResult
import net.minecraft.server.level.ServerPlayer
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
import net.neoforged.neoforge.event.AnvilUpdateEvent as NativeAnvilUpdate
import net.neoforged.neoforge.event.entity.player.PlayerRespawnPositionEvent as NativeRespawnPosition
import net.neoforged.neoforge.event.entity.player.CanPlayerSleepEvent as NativeSleep
import net.neoforged.neoforge.event.entity.player.CanContinueSleepingEvent as NativeContinue
import net.neoforged.neoforge.event.entity.player.CriticalHitEvent as NativeCritical
import net.neoforged.neoforge.event.entity.player.SweepAttackEvent as NativeSweep
import net.neoforged.neoforge.event.entity.player.ItemFishedEvent as NativeFished
import cn.coostack.cooparticlesapi.event.events.item.GrindstoneEvent
import net.neoforged.neoforge.event.GrindstoneEvent as NativeGrindstone
import net.neoforged.neoforge.event.enchanting.EnchantmentLevelSetEvent as NativeLevelSet
import net.neoforged.neoforge.event.enchanting.GetEnchantmentLevelEvent as NativeQuery
import net.neoforged.neoforge.event.entity.player.PlayerEnchantItemEvent as NativeEnchant
import net.neoforged.neoforge.event.entity.player.AnvilRepairEvent as NativeAnvilRepair
import cn.coostack.cooparticlesapi.event.events.entity.player.PlayerUseBlockEvent.Decision
import net.neoforged.neoforge.event.entity.player.PlayerSetSpawnEvent as NativeSpawn
import net.neoforged.neoforge.event.entity.player.PlayerWakeUpEvent as NativeWake
import net.neoforged.neoforge.event.entity.player.PlayerXpEvent
import net.neoforged.neoforge.event.entity.player.TradeWithVillagerEvent
import net.neoforged.neoforge.event.tick.PlayerTickEvent

/** 在原生事件线程同步转发，保留先前监听器对可变参数的修改。 */
@EventBusSubscriber(modid = CooParticlesConstants.MOD_ID)
object NeoPlayerEvents {
    @SubscribeEvent @JvmStatic
    fun loaded(e: NativePlayer.LoadFromFile) {
        PlayerFiles.loaded(e.entity, e.playerDirectory, e.playerUUID)
    }

    @SubscribeEvent @JvmStatic
    fun saved(e: NativePlayer.SaveToFile) {
        PlayerFiles.saved(e.entity, e.playerDirectory, e.playerUUID)
    }

    @SubscribeEvent @JvmStatic
    fun respawnPosition(e: NativeRespawnPosition) {
        val event = RespawnPositions.select(e.entity as ServerPlayer, e.originalDimensionTransition, e.isFromEndFight,
            e.dimensionTransition, e.copyOriginalSpawnPosition())
        e.dimensionTransition = event.dimensionTransition
        e.setCopyOriginalSpawnPosition(event.copyOriginalSpawnPosition)
    }

    @SubscribeEvent @JvmStatic
    fun canSleep(e: NativeSleep) {
        e.problem = SleepDecisions.start(e.entity, e.pos, e.vanillaProblem, e.problem)
    }

    @SubscribeEvent @JvmStatic
    fun continueSleep(e: NativeContinue) {
        e.setContinueSleeping(SleepDecisions.keep(e.entity, e.problem, e.mayContinueSleeping()))
    }

    @SubscribeEvent @JvmStatic
    fun critical(e: NativeCritical) {
        val event = CriticalHitEvent(e.entity, e.target, e.isVanillaCritical, e.vanillaMultiplier)
        event.isCriticalHit = e.isCriticalHit
        event.damageMultiplier = e.damageMultiplier
        event.disableSweep = e.disableSweep()
        PlayerAttackDecisions.critical(event)
        e.isCriticalHit = event.isCriticalHit
        e.damageMultiplier = event.damageMultiplier
        e.setDisableSweep(event.disableSweep)
    }

    @SubscribeEvent @JvmStatic
    fun sweep(e: NativeSweep) {
        val event = SweepAttackEvent(e.entity, e.target, e.isVanillaSweep)
        event.isSweeping = e.isSweeping
        PlayerAttackDecisions.sweep(event)
        e.isSweeping = event.isSweeping
        if (event.isCancelled) e.isCanceled = true
    }

    @SubscribeEvent @JvmStatic
    fun fished(e: NativeFished) {
        val result = FishingEvents.caught(e.entity, e.hookEntity, (e as FishingLoot).fishingLoot(), e.rodDamage)
        e.damageRodBy(result.rodDamage)
        if (result.isCancelled) e.isCanceled = true
    }

    @SubscribeEvent @JvmStatic
    fun query(e: NativeQuery) {
        EnchantmentQueries.publish(e.stack, e.enchantments, e.targetEnchant)
    }

    @SubscribeEvent @JvmStatic
    fun grindPreview(e: NativeGrindstone.OnPlaceItem) {
        val result = CooEventBus.call(GrindstoneEvent.OnPlaceItem(e.topItem, e.bottomItem, e.xp, e.output))
        if (result.isCancelled) e.isCanceled = true else {
            e.output = result.output
            e.xp = result.xp
        }
    }

    @SubscribeEvent @JvmStatic
    fun grindTake(e: NativeGrindstone.OnTakeItem) {
        val result = CooEventBus.call(GrindstoneEvent.OnTakeItem(e.topItem, e.bottomItem, e.xp, e.newTopItem, e.newBottomItem))
        if (result.isCancelled) e.isCanceled = true else {
            e.newTopItem = result.newTopItem
            e.newBottomItem = result.newBottomItem
            e.xp = result.xp
        }
    }

    @SubscribeEvent @JvmStatic
    fun enchantLevel(e: NativeLevelSet) {
        e.enchantLevel = EnchantmentQueries.level(e.level, e.pos, e.enchantRow, e.power, e.item, e.originalLevel, e.enchantLevel)
    }

    @SubscribeEvent @JvmStatic
    fun enchanted(e: NativeEnchant) {
        EnchantmentQueries.applied(e.entity, e.enchantedItem, e.enchantments)
    }

    @SubscribeEvent @JvmStatic
    fun anvilUpdate(e: NativeAnvilUpdate) {
        val event = CooEventBus.call(AnvilUpdateEvent(e.player, e.left, e.right, e.name, e.cost, e.output, e.materialCost))
        if (event.isCancelled) {
            e.isCanceled = true
            return
        }
        e.output = event.output
        e.cost = event.cost
        e.materialCost = event.materialCost
    }

    @SubscribeEvent @JvmStatic
    fun anvilRepair(e: NativeAnvilRepair) {
        e.breakChance = CooEventBus.call(AnvilRepairEvent(e.entity, e.left, e.right, e.output, e.breakChance)).breakChance
    }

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
        val action = when (e.action) {
            PlayerInteractEvent.LeftClickBlock.Action.START -> {
                val event = CooEventBus.call(PlayerAttackBlockEvent(e.entity, e.pos, e.face))
                applyMining(e, event.isCancelled, event.useBlock, event.useItem)
                return
            }
            PlayerInteractEvent.LeftClickBlock.Action.CLIENT_HOLD -> PlayerMiningEvent.Action.CLIENT_HOLD
            PlayerInteractEvent.LeftClickBlock.Action.STOP -> PlayerMiningEvent.Action.STOP
            PlayerInteractEvent.LeftClickBlock.Action.ABORT -> PlayerMiningEvent.Action.ABORT
        }
        val event = CooEventBus.call(PlayerMiningEvent(e.entity, e.pos, e.face, action))
        applyMining(e, event.isCancelled, event.useBlock, event.useItem)
    }

    private fun applyMining(e: PlayerInteractEvent.LeftClickBlock, cancel: Boolean, block: Decision, item: Decision) {
        if (cancel) {
            e.isCanceled = true
            return
        }
        if (block != Decision.DEFAULT) e.useBlock = if (block == Decision.ALLOW) TriState.TRUE else TriState.FALSE
        if (item != Decision.DEFAULT) e.useItem = if (item == Decision.ALLOW) TriState.TRUE else TriState.FALSE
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
