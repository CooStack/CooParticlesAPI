package cn.coostack.cooparticlesapi.event.events.entity

import net.minecraft.core.SectionPos
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity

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
