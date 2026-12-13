package cn.coostack.cooparticlesapi.event.events.entity.projectile

import cn.coostack.cooparticlesapi.event.api.EventCancelable
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.phys.HitResult

/**
 * 投射物处理命中前在当前逻辑侧派发，未命中时不触发。
 * @property projectile 命中的投射物
 * @property rayTraceResult 方块或实体碰撞结果
 */
class ProjectileImpactEvent(val projectile: Projectile, val rayTraceResult: HitResult) :
    ProjectileEvent(projectile), EventCancelable {
    /** 跳过本次命中，不主动移除投射物。 */
    override var isCancelled = false
}
