package cn.coostack.cooparticlesapi.event.events.entity.living

import cn.coostack.cooparticlesapi.event.api.EventCancelable
import cn.coostack.cooparticlesapi.event.events.entity.LivingEntityEvent
import net.minecraft.core.BlockPos
import net.minecraft.core.Holder
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ItemStack

/** 生物同步回调，运行在调用原版方法的一侧，不跨端同步。living 为操作主体。 */
abstract class LivingActionEvent(val living: LivingEntity) : LivingEntityEvent(living)

/** 可阻止当前方法继续执行的事件，living 为操作主体，不回滚调用者先前的操作。 */
abstract class LivingAttemptEvent(living: LivingEntity) : LivingActionEvent(living), EventCancelable {
    override var isCancelled = false
}

/** living 进入服务端受伤判定，source 为来源，amount 为此时的输入伤害，尚未检查无敌帧。 */
class LivingIncomingDamageEvent(living: LivingEntity, val source: DamageSource, val amount: Float) :
    LivingAttemptEvent(living)

/** living 进入实际伤害计算，source 为来源，amount 尚未扣除护甲、抗性与吸收。 */
class LivingDamagePreEvent(living: LivingEntity, val source: DamageSource, val amount: Float) :
    LivingActionEvent(living)

/** living 完成伤害计算，source 为来源，amount 为本次生命值净减少量，可能为零。 */
class LivingDamagePostEvent(living: LivingEntity, val source: DamageSource, val amount: Float) :
    LivingActionEvent(living)

/** living 即将执行死亡逻辑，source 为致死来源；取消时监听器应自行恢复正生命值。 */
class LivingDeathEvent(living: LivingEntity, val source: DamageSource) : LivingAttemptEvent(living)

/** living 尝试治疗，amount 为未按生命上限截断的请求恢复量。 */
class LivingHealEvent(living: LivingEntity, val amount: Float) : LivingAttemptEvent(living)

/** living 尝试击退，strength 为抗性折算前的力度，x 和 z 是原版传入的水平分量。 */
class LivingKnockBackEvent(living: LivingEntity, val strength: Double, val x: Double, val z: Double) :
    LivingAttemptEvent(living)

/** living 尝试摔落结算，distance 为跌落格数，multiplier 为倍率，source 为伤害来源。 */
class LivingFallEvent(living: LivingEntity, val distance: Float, val multiplier: Float, val source: DamageSource) :
    LivingAttemptEvent(living)

/** living 从地面起跳的方法已返回。 */
class LivingJumpEvent(living: LivingEntity) : LivingActionEvent(living)

/** living 开始在 pos 所在位置睡眠。 */
class LivingSleepEvent(living: LivingEntity, val pos: BlockPos) : LivingActionEvent(living)

/** living 退出睡眠，pos 为退出前的床位置。 */
class LivingWakeUpEvent(living: LivingEntity, val pos: BlockPos) : LivingActionEvent(living)

/** living 的 slot 装备改变，previous 和 current 为前后物品的独立副本。 */
class LivingEquipmentChangeEvent(
    living: LivingEntity, val slot: EquipmentSlot, val previous: ItemStack, val current: ItemStack
) : LivingActionEvent(living)

/** living 即将尝试加入 effect，source 为可空施加者。取消不影响强制添加路径。 */
class MobEffectApplyEvent(living: LivingEntity, val effect: MobEffectInstance, val source: Entity?) :
    LivingAttemptEvent(living) {
    /** 空值使用原版判定，真强制允许，假与旧取消标志等价。 */
    var result: Boolean? = null
        get() = if (isCancelled) false else field
        set(value) {
            field = value?.takeIf { it }
            isCancelled = value == false
        }
}

/** living 新增了 effect，source 为可空施加者。效果实例为原版引用，只读使用。 */
class MobEffectAddedEvent(living: LivingEntity, val effect: MobEffectInstance, val source: Entity?) :
    LivingActionEvent(living)

/** living 更新 effect，reapply 指示是否重算属性，source 为可空来源，包含周期刷新。 */
class MobEffectUpdatedEvent(
    living: LivingEntity, val effect: MobEffectInstance, val reapply: Boolean, val source: Entity?
) : LivingActionEvent(living)

/** living 主动按类型移除 effect 前触发，不拦截过期与批量清除。 */
class MobEffectRemoveEvent @JvmOverloads constructor(
    living: LivingEntity, val effect: Holder<MobEffect>, val cure: String? = null,
    val instance: MobEffectInstance? = living.getEffect(effect)
) : LivingAttemptEvent(living) {
}

/** [living] 的 [effect] 即将到期；取消会保留实例，后续刻可能再次到期。 */
class MobEffectExpiredEvent(living: LivingEntity, val effect: MobEffectInstance) : LivingAttemptEvent(living)

/** [living] 已通过适用性检查，[source] 的新 [effect] 尚未与 [previous] 合并。 */
class MobEffectAddingEvent(living: LivingEntity, val previous: MobEffectInstance?, val effect: MobEffectInstance, val source: Entity?) :
    LivingActionEvent(living)

/** living 已移除 effect，包含过期和批量清除时的原版移除回调。 */
class MobEffectRemovedEvent(living: LivingEntity, val effect: MobEffectInstance) : LivingActionEvent(living)
