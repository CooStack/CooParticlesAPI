package cn.coostack.cooparticlesapi.event.events.entity.living

import cn.coostack.cooparticlesapi.event.events.entity.EntityEvent
import net.minecraft.core.BlockPos
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.monster.EnderMan
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.block.state.BlockState

/** 可为本次行为覆盖世界的生物破坏规则。 */
class EntityMobGriefingEvent(entity: Entity, val isMobGriefingEnabled: Boolean, var canGrief: Boolean) : EntityEvent(entity)

/** 方块通过破坏条件后派发，取消将保留当前方块。 */
class LivingDestroyBlockEvent(living: LivingEntity, val pos: BlockPos, val state: BlockState) : LivingAttemptEvent(living)

/** 玩家没有佩戴有效面具时，取消可阻止此次对视激怒末影人。 */
class EnderManAngerEvent(living: EnderMan, val player: Player) : LivingAttemptEvent(living)
