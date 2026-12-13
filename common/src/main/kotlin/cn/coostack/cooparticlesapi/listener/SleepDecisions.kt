package cn.coostack.cooparticlesapi.listener

import cn.coostack.cooparticlesapi.event.CooEventBus
import cn.coostack.cooparticlesapi.event.events.entity.living.CanContinueSleepingEvent
import cn.coostack.cooparticlesapi.event.events.entity.player.CanPlayerSleepEvent
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player.BedSleepingProblem

/** 保留先前平台监听器的判定，不缓存上次尝试。 */
object SleepDecisions {
    @JvmStatic
    fun start(player: ServerPlayer, pos: BlockPos, original: BedSleepingProblem?, current: BedSleepingProblem?): BedSleepingProblem? =
        CooEventBus.call(CanPlayerSleepEvent(player, pos, original, current)).problem

    @JvmStatic
    fun keep(living: LivingEntity, problem: BedSleepingProblem?, current: Boolean): Boolean =
        CooEventBus.call(CanContinueSleepingEvent(living, problem, current)).continueSleeping
}
