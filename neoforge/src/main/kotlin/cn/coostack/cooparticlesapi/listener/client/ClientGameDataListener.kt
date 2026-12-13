package cn.coostack.cooparticlesapi.listener.client

import cn.coostack.cooparticlesapi.CooParticlesConstants
import cn.coostack.cooparticlesapi.event.CooEventBus
import cn.coostack.cooparticlesapi.event.events.client.ClientAddAttributeTooltipsEvent
import cn.coostack.cooparticlesapi.event.events.client.ClientAddSectionGeometryEvent
import cn.coostack.cooparticlesapi.event.events.client.ClientGatherSkippedAttributeTooltipsEvent
import cn.coostack.cooparticlesapi.event.events.client.ClientCalculatePlayerTurnEvent
import cn.coostack.cooparticlesapi.event.events.client.ClientChatLayoutEvent
import cn.coostack.cooparticlesapi.event.events.client.ClientDebugTextEvent
import cn.coostack.cooparticlesapi.event.events.client.ClientEntityHighlightEvent
import cn.coostack.cooparticlesapi.event.events.client.ClientComputeFovModifierEvent
import cn.coostack.cooparticlesapi.event.events.client.ClientDetachedCameraDistanceEvent
import cn.coostack.cooparticlesapi.event.events.client.ClientGatherEffectScreenTooltipsEvent
import cn.coostack.cooparticlesapi.event.events.client.ClientRenderArmEvent
import cn.coostack.cooparticlesapi.event.events.client.ClientRenderBlockScreenEffectEvent
import cn.coostack.cooparticlesapi.event.events.client.ClientRenderInventoryMobEffectsEvent
import cn.coostack.cooparticlesapi.event.events.client.ClientRenderItemInFrameEvent
import cn.coostack.cooparticlesapi.event.events.client.ClientScreenshotEvent
import cn.coostack.cooparticlesapi.event.events.client.ClientPauseChangeEvent as CooPauseEvent
import cn.coostack.cooparticlesapi.event.events.client.ClientSelectMusicEvent
import cn.coostack.cooparticlesapi.event.events.client.ClientPlayerChangeGameTypeEvent as CooGameTypeEvent
import cn.coostack.cooparticlesapi.event.events.client.ClientRecipesUpdatedEvent
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.AddAttributeTooltipsEvent
import net.neoforged.neoforge.client.event.AddSectionGeometryEvent
import net.neoforged.neoforge.client.event.GatherSkippedAttributeTooltipsEvent
import net.neoforged.neoforge.client.event.CalculateDetachedCameraDistanceEvent
import net.neoforged.neoforge.client.event.CalculatePlayerTurnEvent
import net.neoforged.neoforge.client.event.ClientPauseChangeEvent
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent
import net.neoforged.neoforge.client.event.RenderHighlightEvent
import net.neoforged.neoforge.client.event.GatherEffectScreenTooltipsEvent
import net.neoforged.neoforge.client.event.RenderArmEvent
import net.neoforged.neoforge.client.event.RenderBlockScreenEffectEvent
import net.neoforged.neoforge.client.event.RenderItemInFrameEvent
import net.neoforged.neoforge.client.event.ScreenshotEvent
import net.neoforged.neoforge.client.event.ScreenEvent
import net.neoforged.neoforge.client.event.SelectMusicEvent
import net.neoforged.neoforge.client.event.ClientPlayerChangeGameTypeEvent
import net.neoforged.neoforge.client.event.RecipesUpdatedEvent

@EventBusSubscriber(modid = CooParticlesConstants.MOD_ID, value = [Dist.CLIENT])
object ClientGameDataListener {
    @JvmStatic
    @SubscribeEvent
    fun geometry(event: AddSectionGeometryEvent) {
        val result = CooEventBus.call(ClientAddSectionGeometryEvent(event.sectionOrigin.immutable(), event.level))
        result.renderers.forEach { renderer ->
            event.addRenderer { context ->
                renderer.render(ClientAddSectionGeometryEvent.Context(context.region, context.poseStack) { layer ->
                    context.getOrCreateChunkBuffer(layer)
                })
            }
        }
    }

    @JvmStatic
    @SubscribeEvent
    fun filterAttributes(event: GatherSkippedAttributeTooltipsEvent) {
        val context = event.context
        val result = CooEventBus.call(ClientGatherSkippedAttributeTooltipsEvent(
            event.stack, context, context.player(), context.flag(), event.isSkippingAll
        ))
        event.setSkipAll(result.skipAll)
        result.skippedIds.forEach(event::skipId)
        result.skippedGroups.forEach(event::skipGroup)
    }

    @JvmStatic
    @SubscribeEvent
    fun addAttributes(event: AddAttributeTooltipsEvent) {
        val context = event.context
        val result = CooEventBus.call(ClientAddAttributeTooltipsEvent(
            event.stack, context, context.player(), context.flag(), event.shouldShow()
        ))
        result.lines.forEach { event.addTooltipLines(it) }
    }

    @JvmStatic
    @SubscribeEvent
    fun screenEffect(event: RenderBlockScreenEffectEvent) {
        val type = ClientRenderBlockScreenEffectEvent.OverlayType.valueOf(event.overlayType.name)
        val result = CooEventBus.call(ClientRenderBlockScreenEffectEvent(
            event.player, event.poseStack, type, event.blockState, event.blockPos
        ))
        if (result.isCancelled) event.isCanceled = true
    }

    @JvmStatic
    @SubscribeEvent
    fun chat(event: CustomizeGuiOverlayEvent.Chat) {
        val result = CooEventBus.call(ClientChatLayoutEvent(event.window, event.guiGraphics, event.partialTick, event.posX, event.posY))
        event.posX = result.posX
        event.posY = result.posY
    }

    @JvmStatic
    @SubscribeEvent
    fun debug(event: CustomizeGuiOverlayEvent.DebugText) {
        CooEventBus.call(ClientDebugTextEvent(event.window, event.guiGraphics, event.partialTick, event.left, event.right))
    }

    @JvmStatic
    @SubscribeEvent
    fun highlight(event: RenderHighlightEvent.Entity) {
        CooEventBus.call(ClientEntityHighlightEvent(
            event.levelRenderer, event.camera, event.target, event.deltaTracker, event.poseStack, event.multiBufferSource
        ))
    }

    @JvmStatic
    @SubscribeEvent
    fun screenshot(event: ScreenshotEvent) {
        val result = CooEventBus.call(ClientScreenshotEvent(event.image, event.screenshotFile, event.resultMessage))
        event.screenshotFile = result.screenshotFile
        event.resultMessage = result.resultMessage
        if (result.isCancelled) event.isCanceled = true
    }

    @JvmStatic
    @SubscribeEvent
    fun frame(event: RenderItemInFrameEvent) {
        val result = CooEventBus.call(ClientRenderItemInFrameEvent(
            event.itemFrameEntity, event.renderer, event.poseStack, event.multiBufferSource, event.packedLight
        ))
        if (result.isCancelled) event.isCanceled = true
    }

    @JvmStatic
    @SubscribeEvent
    fun arm(event: RenderArmEvent) {
        val result = CooEventBus.call(ClientRenderArmEvent(
            event.poseStack, event.multiBufferSource, event.packedLight, event.player, event.arm
        ))
        if (result.isCancelled) event.isCanceled = true
    }

    @JvmStatic
    @SubscribeEvent
    fun effects(event: ScreenEvent.RenderInventoryMobEffects) {
        val result = CooEventBus.call(ClientRenderInventoryMobEffectsEvent(
            event.screen, event.availableSpace, event.isCompact, event.horizontalOffset
        ))
        event.isCompact = result.isCompact
        event.horizontalOffset = result.horizontalOffset
        if (result.isCancelled) event.isCanceled = true
    }

    @JvmStatic
    @SubscribeEvent
    fun tooltip(event: GatherEffectScreenTooltipsEvent) {
        CooEventBus.call(ClientGatherEffectScreenTooltipsEvent(event.screen, event.effectInstance, event.tooltip))
    }

    @JvmStatic
    @SubscribeEvent
    fun pausePre(event: ClientPauseChangeEvent.Pre) {
        if (CooEventBus.call(CooPauseEvent.Pre(event.isPaused)).isCancelled) event.isCanceled = true
    }

    @JvmStatic
    @SubscribeEvent
    fun pausePost(event: ClientPauseChangeEvent.Post) {
        CooEventBus.call(CooPauseEvent.Post(event.isPaused))
    }

    @JvmStatic
    @SubscribeEvent
    fun distance(event: CalculateDetachedCameraDistanceEvent) {
        event.distance = CooEventBus.call(ClientDetachedCameraDistanceEvent(
            event.camera, event.isCameraFlipped, event.entityScalingFactor, event.distance
        )).distance
    }

    @JvmStatic
    @SubscribeEvent
    fun turn(event: CalculatePlayerTurnEvent) {
        val result = CooEventBus.call(ClientCalculatePlayerTurnEvent(event.mouseSensitivity, event.cinematicCameraEnabled))
        event.mouseSensitivity = result.mouseSensitivity
        event.cinematicCameraEnabled = result.cinematicCameraEnabled
    }

    @JvmStatic
    @SubscribeEvent
    fun fov(event: ComputeFovModifierEvent) {
        event.newFovModifier = CooEventBus.call(ClientComputeFovModifierEvent(
            event.player, event.fovModifier, event.newFovModifier
        )).newFovModifier
    }

    @JvmStatic
    @SubscribeEvent
    fun music(event: SelectMusicEvent) {
        val result = CooEventBus.call(ClientSelectMusicEvent(event.originalMusic, event.playingMusic, event.music))
        event.music = result.music
        if (result.isCancelled) event.isCanceled = true
    }

    @JvmStatic
    @SubscribeEvent
    fun recipes(event: RecipesUpdatedEvent) {
        CooEventBus.call(ClientRecipesUpdatedEvent(event.recipeManager))
    }

    @JvmStatic
    @SubscribeEvent
    fun gameType(event: ClientPlayerChangeGameTypeEvent) {
        CooEventBus.call(CooGameTypeEvent(event.info, event.currentGameType, event.newGameType))
    }
}
