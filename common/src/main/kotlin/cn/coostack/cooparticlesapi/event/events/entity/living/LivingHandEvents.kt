package cn.coostack.cooparticlesapi.event.events.entity.living

import cn.coostack.cooparticlesapi.event.events.entity.LivingEntityEvent
import net.minecraft.world.InteractionHand
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ItemStack

/** 找到图腾后、扣除物品前触发。取消仅跳过当前手。 */
class LivingUseTotemEvent(
    living: LivingEntity,
    val source: DamageSource,
    val totem: ItemStack,
    val handHolding: InteractionHand
) : LivingAttemptEvent(living)

/** 交换前可替换目标栈，取消时两手均不变。 */
class LivingSwapHandsEvent(
    living: LivingEntity,
    var itemSwappedToMainHand: ItemStack,
    var itemSwappedToOffHand: ItemStack
) : LivingAttemptEvent(living)

/** 查询弹药后可替换结果，查询本身不扣除物品。 */
class LivingGetProjectileEvent(
    living: LivingEntity,
    val projectileWeaponItemStack: ItemStack,
    var projectileItemStack: ItemStack
) : LivingEntityEvent(living)
