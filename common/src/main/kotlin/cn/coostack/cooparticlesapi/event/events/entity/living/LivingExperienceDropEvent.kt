package cn.coostack.cooparticlesapi.event.events.entity.living

import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player

/**
 * 服务端通过经验掉落条件后、发放经验前触发。取消将经验归零，不影响物品掉落。
 * @param living 掉落经验的生物
 * @param attackingPlayer 最近攻击生物的玩家，可能为空
 * @param originalExperience 原始经验点数
 * @param droppedExperience 本次发放的经验点数，可能已被平台监听器修改
 */
class LivingExperienceDropEvent(
    living: LivingEntity,
    val attackingPlayer: Player?,
    val originalExperience: Int,
    var droppedExperience: Int = originalExperience
) : LivingAttemptEvent(living)
