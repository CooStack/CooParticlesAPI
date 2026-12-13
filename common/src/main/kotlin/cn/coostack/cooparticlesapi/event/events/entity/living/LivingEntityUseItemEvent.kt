package cn.coostack.cooparticlesapi.event.events.entity.living

import cn.coostack.cooparticlesapi.event.api.EventCancelable
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ItemStack

/**
 * 持续使用物品的同步事件。监听父类可接收四个阶段；逻辑两侧分别触发。
 * @param living 使用者
 * @param item 正在使用的物品，完成阶段提供结算前副本
 * @param hand 使用的手
 * @param duration 当前剩余游戏刻，只有开始和更新阶段的修改参与倒计时
 */
sealed class LivingEntityUseItemEvent(
    living: LivingEntity, val item: ItemStack, val hand: InteractionHand, var duration: Int
) : LivingActionEvent(living) {
    /** living 尝试用 hand 使用 item，duration 是初始时长；取消或负数阻止开始，零允许开始。 */
    class Start(living: LivingEntity, item: ItemStack, hand: InteractionHand, duration: Int) :
        LivingEntityUseItemEvent(living, item, hand, duration), EventCancelable {
        override var isCancelled = false
    }

    /** living 用 hand 更新 item，duration 在递减前回写；取消相当于设为负一，不直接终止方法。 */
    class Tick(living: LivingEntity, item: ItemStack, hand: InteractionHand, duration: Int) :
        LivingEntityUseItemEvent(living, item, hand, duration), EventCancelable {
        override var isCancelled = false
    }

    /** living 用 hand 释放 item，duration 为剩余刻数；取消仅跳过物品释放调用，仍执行后续清理。 */
    class Stop(living: LivingEntity, item: ItemStack, hand: InteractionHand, duration: Int) :
        LivingEntityUseItemEvent(living, item, hand, duration), EventCancelable {
        override var isCancelled = false
    }

    /** living 用 hand 完成使用，item 为事前副本，duration 为事前剩余刻数，resultStack 可替换结算结果。 */
    class Finish(living: LivingEntity, item: ItemStack, hand: InteractionHand, duration: Int, var resultStack: ItemStack) :
        LivingEntityUseItemEvent(living, item, hand, duration)
}
