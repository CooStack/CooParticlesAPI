package cn.coostack.cooparticlesapi.event.events.entity.living

import cn.coostack.cooparticlesapi.event.events.entity.LivingEntityEvent
import net.minecraft.world.entity.LivingEntity

/** 每次更新空气值前触发。可以切换补气和耗气，两个数量均按非负值处理。 */
class LivingBreatheEvent(
    living: LivingEntity,
    var canBreathe: Boolean,
    consumeAirAmount: Int,
    refillAirAmount: Int
) : LivingEntityEvent(living) {
    var consumeAirAmount = consumeAirAmount.coerceAtLeast(0)
        set(value) { field = value.coerceAtLeast(0) }
    var refillAirAmount = refillAirAmount.coerceAtLeast(0)
        set(value) { field = value.coerceAtLeast(0) }
}

/** 空气值不为正时触发。取消时保留当前空气值，不产生气泡和溺水伤害。 */
class LivingDrownEvent(
    living: LivingEntity,
    var isDrowning: Boolean,
    var damageAmount: Float,
    var bubbleCount: Int
) : LivingAttemptEvent(living)
