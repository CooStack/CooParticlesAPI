package cn.coostack.cooparticlesapi.event.events.entity

import net.minecraft.core.SectionPos
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityDimensions
import net.minecraft.world.entity.ExperienceOrb
import net.minecraft.world.entity.Pose
import net.minecraft.world.entity.player.Player

/** 经验球重新寻找跟随目标时触发，设为空可阻止本次吸引。 */
class XpOrbTargetingEvent(val xpOrb: ExperienceOrb, val scanDistance: Double, var followingPlayer: Player?) : EntityEvent(xpOrb)

/** 构造阶段或姿态刷新时修改尺寸。构造阶段的子类字段可能尚未初始化。 */
class EntitySizeEvent(entity: Entity, val pose: Pose, val oldSize: EntityDimensions, var newSize: EntityDimensions) : EntityEvent(entity)

/** 区段绑定更新后派发，纵向移动不一定改变区块。 */
class EntityEnteringSectionEvent(entity: Entity, val packedOldPos: Long, val packedNewPos: Long) : EntityEvent(entity) {
    val oldPos: SectionPos get() = SectionPos.of(packedOldPos)
    val newPos: SectionPos get() = SectionPos.of(packedNewPos)
    val didChunkChange: Boolean get() = oldPos.x() != newPos.x() || oldPos.z() != newPos.z()
}

/** 基础实体无敌判定返回前，修改仅影响当前检查。 */
class EntityInvulnerabilityCheckEvent(
    entity: Entity,
    val source: DamageSource,
    val originalInvulnerability: Boolean,
    var isInvulnerable: Boolean = originalInvulnerability
) : EntityEvent(entity)
