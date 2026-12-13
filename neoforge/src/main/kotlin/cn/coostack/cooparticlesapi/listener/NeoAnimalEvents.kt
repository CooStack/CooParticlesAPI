package cn.coostack.cooparticlesapi.listener

import cn.coostack.cooparticlesapi.event.CooEventBus
import cn.coostack.cooparticlesapi.event.events.entity.living.AnimalTamePreEvent
import cn.coostack.cooparticlesapi.event.events.entity.living.BabyEntitySpawnPreEvent
import net.minecraft.world.entity.animal.Animal
import net.minecraft.world.entity.animal.Fox
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.event.entity.living.AnimalTameEvent
import net.neoforged.neoforge.event.entity.living.BabyEntitySpawnEvent

@EventBusSubscriber
object NeoAnimalEvents {
    @JvmStatic @SubscribeEvent
    fun tame(event: AnimalTameEvent) {
        val animal = event.entity as? Animal ?: return
        if (CooEventBus.call(AnimalTamePreEvent(animal, event.tamer)).isCancelled) event.isCanceled = true
    }

    @JvmStatic @SubscribeEvent
    fun breed(event: BabyEntitySpawnEvent) {
        val first = event.parentA as? Animal ?: return
        val second = event.parentB as? Animal ?: return
        val pre = CooEventBus.call(BabyEntitySpawnPreEvent(first, second, event.child))
        if (pre.isCancelled) event.isCanceled = true
        else if (first !is Fox || pre.child == null || pre.child is Fox) event.child = pre.child
    }
}
