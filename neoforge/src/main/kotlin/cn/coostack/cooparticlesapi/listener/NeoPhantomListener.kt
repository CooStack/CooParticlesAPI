package cn.coostack.cooparticlesapi.listener

import cn.coostack.cooparticlesapi.event.CooEventBus
import cn.coostack.cooparticlesapi.event.events.entity.player.PlayerSpawnPhantomsEvent
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.event.entity.player.PlayerSpawnPhantomsEvent as NativePhantoms
import net.neoforged.neoforge.event.entity.player.PlayerSpawnPhantomsEvent.Result

@EventBusSubscriber
object NeoPhantomListener {
    @JvmStatic
    @SubscribeEvent
    fun spawn(native: NativePhantoms) {
        val event = PlayerSpawnPhantomsEvent(native.entity, native.phantomsToSpawn)
        event.result = when (native.result) {
            Result.ALLOW -> true
            Result.DENY -> false
            else -> null
        }
        CooEventBus.call(event)
        native.phantomsToSpawn = event.phantomsToSpawn
        native.result = when (event.result) {
            true -> Result.ALLOW
            false -> Result.DENY
            null -> Result.DEFAULT
        }
    }
}
