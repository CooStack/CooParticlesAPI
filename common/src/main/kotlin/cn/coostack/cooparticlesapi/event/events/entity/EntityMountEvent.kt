package cn.coostack.cooparticlesapi.event.events.entity

import cn.coostack.cooparticlesapi.event.api.EventCancelable
import net.minecraft.world.entity.Entity

/**
 * 骑乘关系变更前在当前逻辑侧派发，客户端取消不会自动同步至服务器。
 * @param entity 骑乘者
 * @property vehicle 目标载具或将离开的载具
 * @property isMounting 上车时为真，下车时为假
 */
class EntityMountEvent(entity: Entity, val vehicle: Entity, val isMounting: Boolean) :
    EntityEvent(entity), EventCancelable {
    /** 阻止本次骑乘关系变更。 */
    override var isCancelled = false
}
