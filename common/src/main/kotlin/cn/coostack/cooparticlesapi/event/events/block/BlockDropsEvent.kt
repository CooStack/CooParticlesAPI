package cn.coostack.cooparticlesapi.event.events.block

import cn.coostack.cooparticlesapi.event.api.EventCancelable
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState

/**
 * 服务端 [world] 在 [pos] 的 [state] 掉落已确定但尚未生成。不要假定原方块仍在世界内。
 * [blockEntity]、[breaker] 可能缺失，[tool] 可为空栈。[drops] 是当前调用可增删的物品实体列表，
 * 允许为空。只在回调中修改，例如 `event.drops.clear()` 不会阻止 [experience] 指定的经验。
 */
class BlockDropsEvent(
    world: ServerLevel, pos: BlockPos, val state: BlockState, val blockEntity: BlockEntity?,
    val drops: MutableList<ItemEntity>, val breaker: Entity?, val tool: ItemStack, experience: Int
) : BlockEvent(world, pos), EventCancelable {
    /** 附魔处理后的经验点数，负数赋值抛出 [IllegalArgumentException]。 */
    var droppedExperience = experience.also { require(it >= 0) }
        set(value) {
            require(value >= 0) { "方块掉落经验不能为负数" }
            field = value
        }

    /** 取消物品、方块破坏后的回调和经验，不撤销方块破坏。 */
    override var isCancelled = false
}
