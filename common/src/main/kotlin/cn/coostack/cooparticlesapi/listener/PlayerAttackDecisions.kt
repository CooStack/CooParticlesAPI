package cn.coostack.cooparticlesapi.listener

import cn.coostack.cooparticlesapi.event.CooEventBus
import cn.coostack.cooparticlesapi.event.events.entity.player.CriticalHitEvent
import cn.coostack.cooparticlesapi.event.events.entity.player.SweepAttackEvent

/** 依次派发当前攻击的暴击与横扫判定，不在不同攻击间共享决策。 */
object PlayerAttackDecisions {
    @JvmStatic
    fun critical(event: CriticalHitEvent) = CooEventBus.call(event)

    @JvmStatic
    fun sweep(event: SweepAttackEvent) = CooEventBus.call(event)
}
