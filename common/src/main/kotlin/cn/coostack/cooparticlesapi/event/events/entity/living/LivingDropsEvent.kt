package cn.coostack.cooparticlesapi.event.events.entity.living

import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.item.ItemEntity

/**
 * 服务端死亡掉落结算。取消只阻止这批物品入世，不撤销经验或背包变更。
 * @param living 死亡生物
 * @param source 致死伤害来源
 * @param drops 可在回调期间增删的待生成物品实体集合
 * @param isRecentlyHit 是否仍在玩家击中计时内
 */
class LivingDropsEvent(
    living: LivingEntity, val source: DamageSource, val drops: MutableCollection<ItemEntity>, val isRecentlyHit: Boolean
) : LivingAttemptEvent(living)
