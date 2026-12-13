package cn.coostack.cooparticlesapi.listener

import cn.coostack.cooparticlesapi.event.CooEventBus
import cn.coostack.cooparticlesapi.event.events.item.BonemealEvent
import cn.coostack.cooparticlesapi.event.events.item.FurnaceFuelBurnTimeEvent
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.event.entity.player.BonemealEvent as NativeBonemeal
import net.neoforged.neoforge.event.furnace.FurnaceFuelBurnTimeEvent as NativeBurnTime

@EventBusSubscriber
object NeoItemUseListener {
    @JvmStatic
    @SubscribeEvent
    fun bonemeal(native: NativeBonemeal) {
        val event = BonemealEvent(native.player, native.level, native.pos, native.state, native.stack)
        CooEventBus.call(event)
        if (event.isCancelled) native.setSuccessful(event.isSuccessful)
    }

    @JvmStatic
    @SubscribeEvent
    fun fuel(native: NativeBurnTime) {
        val event = FurnaceFuelBurnTimeEvent(native.itemStack, native.burnTime, native.recipeType)
        CooEventBus.call(event)
        if (event.burnTime != native.burnTime) native.burnTime = event.burnTime
        native.isCanceled = event.isCancelled
    }
}
