package cn.coostack.cooparticlesapi.event.events.entity.living

import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player.BedSleepingProblem

/** 持续睡眠检查。problem 为原版拒绝原因，continueSleeping 决定本次检查是否允许继续睡眠。 */
class CanContinueSleepingEvent(living: LivingEntity, val problem: BedSleepingProblem?, var continueSleeping: Boolean) : LivingActionEvent(living)
