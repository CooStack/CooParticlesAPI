package cn.coostack.cooparticlesapi.listener.server

import cn.coostack.cooparticlesapi.CooParticlesConstants
import cn.coostack.cooparticlesapi.event.CooEventBus
import cn.coostack.cooparticlesapi.event.events.entity.EntityConstructingEvent
import cn.coostack.cooparticlesapi.event.events.entity.EntityMountEvent
import cn.coostack.cooparticlesapi.event.events.entity.EntityStruckByLightningEvent
import cn.coostack.cooparticlesapi.event.events.entity.EntityTravelToDimensionEvent
import cn.coostack.cooparticlesapi.event.events.entity.projectile.ProjectileImpactEvent
import cn.coostack.cooparticlesapi.event.events.server.CommandEvent
import cn.coostack.cooparticlesapi.event.events.server.ServerAboutToStartEvent
import cn.coostack.cooparticlesapi.event.events.server.ServerChatEvent
import cn.coostack.cooparticlesapi.event.events.server.ServerStartedEvent
import cn.coostack.cooparticlesapi.event.events.server.ServerStartingEvent
import cn.coostack.cooparticlesapi.event.events.server.ServerStoppingEvent
import net.minecraft.world.phys.HitResult
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.event.CommandEvent as NativeCommand
import net.neoforged.neoforge.event.ServerChatEvent as NativeChat
import net.neoforged.neoforge.event.entity.EntityEvent.EntityConstructing
import net.neoforged.neoforge.event.entity.EntityMountEvent as NativeMount
import net.neoforged.neoforge.event.entity.EntityStruckByLightningEvent as NativeStrike
import net.neoforged.neoforge.event.entity.EntityTravelToDimensionEvent as NativeTravel
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent as NativeImpact
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent as NativeAboutToStart
import net.neoforged.neoforge.event.server.ServerStartedEvent as NativeStarted
import net.neoforged.neoforge.event.server.ServerStartingEvent as NativeStarting
import net.neoforged.neoforge.event.server.ServerStoppingEvent as NativeStopping

/** 在原生游戏总线同步转发服务端及通用实体事件，停止完成通知仍由原入口派发。 */
@EventBusSubscriber(modid = CooParticlesConstants.MOD_ID)
object NeoServerEventBridge {
    @SubscribeEvent
    fun aboutToStart(event: NativeAboutToStart) {
        CooEventBus.call(ServerAboutToStartEvent(event.server))
    }

    @SubscribeEvent
    fun starting(event: NativeStarting) {
        CooEventBus.call(ServerStartingEvent(event.server))
    }

    @SubscribeEvent
    fun started(event: NativeStarted) {
        CooEventBus.call(ServerStartedEvent(event.server))
    }

    @SubscribeEvent
    fun stopping(event: NativeStopping) {
        CooEventBus.call(ServerStoppingEvent(event.server))
    }

    /** 只回写展示内容，不改动签名正文。 */
    @SubscribeEvent
    fun chat(event: NativeChat) {
        val result = CooEventBus.call(ServerChatEvent(event.player, event.rawText, event.message))
        if (result.isCancelled) event.isCanceled = true else event.message = result.message
    }

    /** 将替换的解析结果交回原生命令执行流程。 */
    @SubscribeEvent
    fun command(event: NativeCommand) {
        val result = CooEventBus.call(CommandEvent(event.parseResults))
        if (result.isCancelled) event.isCanceled = true else event.parseResults = result.parseResults
    }

    @SubscribeEvent
    fun construct(event: EntityConstructing) {
        CooEventBus.call(EntityConstructingEvent(event.entity))
    }

    @SubscribeEvent
    fun mount(event: NativeMount) {
        if (CooEventBus.call(EntityMountEvent(event.entityMounting, event.entityBeingMounted, event.isMounting)).isCancelled) {
            event.isCanceled = true
        }
    }

    @SubscribeEvent
    fun travel(event: NativeTravel) {
        if (CooEventBus.call(EntityTravelToDimensionEvent(event.entity, event.dimension)).isCancelled) event.isCanceled = true
    }

    @SubscribeEvent
    fun strike(event: NativeStrike) {
        if (CooEventBus.call(EntityStruckByLightningEvent(event.entity, event.lightning)).isCancelled) event.isCanceled = true
    }

    @SubscribeEvent
    fun impact(event: NativeImpact) {
        if (event.rayTraceResult.type == HitResult.Type.MISS) return
        if (CooEventBus.call(ProjectileImpactEvent(event.projectile, event.rayTraceResult)).isCancelled) event.isCanceled = true
    }
}
