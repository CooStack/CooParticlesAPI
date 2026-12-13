package cn.coostack.cooparticlesapi.event.events.entity

import cn.coostack.cooparticlesapi.event.api.EventCancelable
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.projectile.ThrownEnderpearl
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.Vec3

/**
 * 服务端传送尝试。只派发具体子类；例如可在父类监听器内设置 `event.targetY += 1.0`。
 * @param entity 即将传送的实体
 * @property originalTarget 进入公共总线时的目标快照，不受后续改写影响
 */
sealed class EntityTeleportEvent(entity: Entity, val originalTarget: Vec3) : EntityEvent(entity), EventCancelable {
    /** 派发前实体所在的位置。 */
    val prev: Vec3 = entity.position()
    /** 改写后的绝对目标坐标。 */
    var target = originalTarget
    /** 目标横坐标，单位为方块。 */
    var targetX: Double
        get() = target.x
        set(value) { target = Vec3(value, target.y, target.z) }
    /** 目标高度，单位为方块。 */
    var targetY: Double
        get() = target.y
        set(value) { target = Vec3(target.x, value, target.z) }
    /** 目标纵坐标，单位为方块。 */
    var targetZ: Double
        get() = target.z
        set(value) { target = Vec3(target.x, target.y, value) }
    /** 是否拒绝当前尝试，不撤销已经发生的物品消耗或下车。 */
    override var isCancelled = false

    /**
     * 传送命令校验目标边界前，逐个实体派发。
     * @param entity 被传送实体
     * @param target 已解析的绝对目标
     */
    class TeleportCommand(entity: Entity, target: Vec3) : EntityTeleportEvent(entity, target)

    /**
     * 分散玩家命令逐个实体尝试传送，取消只跳过该实体。
     * @param entity 被分散的实体
     * @param target 本次分配的落点
     */
    class SpreadPlayersCommand(entity: Entity, target: Vec3) : EntityTeleportEvent(entity, target)

    /**
     * 末影人或潜影贝传送。潜影贝按方块向下取整，取消后可继续寻找落点。
     * @property entityLiving 即将传送的生物
     * @param target 候选落点
     */
    class EnderEntity(val entityLiving: LivingEntity, target: Vec3) : EntityTeleportEvent(entityLiving, target)

    /**
     * 玩家末影珍珠落地，在生成末影螨前派发。
     * @property player 珍珠所属玩家
     * @param target 珍珠位置
     * @property pearlEntity 落地的珍珠
     * @property originalAttackDamage 进入总线时的摔落伤害点数
     * @property hitResult 本次撞击结果，原生事件未提供时为空
     */
    class EnderPearl(
        val player: ServerPlayer, target: Vec3, val pearlEntity: ThrownEnderpearl,
        val originalAttackDamage: Float, val hitResult: HitResult?
    ) : EntityTeleportEvent(player, target) {
        /** 实际传给摔落伤害流程的伤害点数。 */
        var attackDamage = originalAttackDamage
    }

    /**
     * 紫颂果每个随机候选点派发一次，取消终止剩余尝试。
     * @property entityLiving 食用者
     * @param target 本次随机目标
     */
    class ChorusFruit(val entityLiving: LivingEntity, target: Vec3) : EntityTeleportEvent(entityLiving, target)
}
