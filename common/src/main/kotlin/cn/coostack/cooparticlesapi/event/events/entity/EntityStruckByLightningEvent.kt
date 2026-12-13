package cn.coostack.cooparticlesapi.event.events.entity

import cn.coostack.cooparticlesapi.event.api.EventCancelable
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LightningBolt

/**
 * 服务端闪电处理单个目标前派发。
 * @param entity 将受雷击的实体
 * @property lightning 触发雷击的闪电实体
 */
class EntityStruckByLightningEvent(entity: Entity, val lightning: LightningBolt) :
    EntityEvent(entity), EventCancelable {
    /** 仅跳过当前目标的雷击处理，不影响其他目标。 */
    override var isCancelled = false
}
