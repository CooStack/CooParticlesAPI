package cn.coostack.cooparticlesapi.event.events.entity

import cn.coostack.cooparticlesapi.event.api.EventCancelable
import net.minecraft.resources.ResourceKey
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.Level

/**
 * 服务端执行维度传送前派发，目的地也可能是当前维度。
 * @param entity 发起传送的实体
 * @property dimension 目标维度键
 */
class EntityTravelToDimensionEvent(entity: Entity, val dimension: ResourceKey<Level>) :
    EntityEvent(entity), EventCancelable {
    /** 取消时传送调用返回空值。 */
    override var isCancelled = false
}
