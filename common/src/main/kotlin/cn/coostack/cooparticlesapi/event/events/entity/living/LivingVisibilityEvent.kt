package cn.coostack.cooparticlesapi.event.events.entity.living

import cn.coostack.cooparticlesapi.event.events.entity.LivingEntityEvent
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity

/** 查询生物可见度系数时触发；观察者可能为空。 */
class LivingVisibilityEvent(
    living: LivingEntity,
    val observer: Entity?,
    val originalVisibility: Double
) : LivingEntityEvent(living) {
    var multiplier: Double = 1.0
        private set
    val visibility: Double get() = originalVisibility * multiplier

    fun modifyVisibility(multiplier: Double) {
        this.multiplier *= multiplier
    }
}
