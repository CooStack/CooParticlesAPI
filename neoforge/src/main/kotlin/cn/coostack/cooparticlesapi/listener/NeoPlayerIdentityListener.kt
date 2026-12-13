package cn.coostack.cooparticlesapi.listener

import cn.coostack.cooparticlesapi.event.CooEventBus
import cn.coostack.cooparticlesapi.event.events.entity.player.PermissionsChangedEvent
import cn.coostack.cooparticlesapi.event.events.entity.player.PlayerFlyableFallEvent
import cn.coostack.cooparticlesapi.event.events.entity.player.PlayerNameFormatEvent
import cn.coostack.cooparticlesapi.event.events.entity.player.PlayerTabListNameFormatEvent
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.event.entity.player.PermissionsChangedEvent as NativePermissions
import net.neoforged.neoforge.event.entity.player.PlayerFlyableFallEvent as NativeFlyableFall
import net.neoforged.neoforge.event.entity.player.PlayerEvent.NameFormat
import net.neoforged.neoforge.event.entity.player.PlayerEvent.TabListNameFormat

@EventBusSubscriber
object NeoPlayerIdentityListener {
    @JvmStatic
    @SubscribeEvent
    fun permissions(native: NativePermissions) {
        val event = PermissionsChangedEvent(native.entity, native.newLevel, native.oldLevel)
        CooEventBus.call(event)
        if (event.isCancelled) native.isCanceled = true
    }

    @JvmStatic
    @SubscribeEvent
    fun name(native: NameFormat) {
        val event = PlayerNameFormatEvent(native.entity, native.username, native.displayname)
        CooEventBus.call(event)
        native.displayname = event.displayName
    }

    @JvmStatic
    @SubscribeEvent
    fun tab(native: TabListNameFormat) {
        val event = PlayerTabListNameFormatEvent(native.entity, native.displayName)
        CooEventBus.call(event)
        native.displayName = event.displayName
    }

    @JvmStatic
    @SubscribeEvent
    fun fall(native: NativeFlyableFall) {
        val event = PlayerFlyableFallEvent(native.entity, native.distance, native.multiplier)
        CooEventBus.call(event)
        native.distance = event.distance
        native.multiplier = event.multiplier
    }
}
