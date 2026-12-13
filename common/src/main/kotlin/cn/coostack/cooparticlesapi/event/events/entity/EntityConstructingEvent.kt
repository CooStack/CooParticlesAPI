package cn.coostack.cooparticlesapi.event.events.entity

import net.minecraft.world.entity.Entity

/**
 * 实体基类构造阶段通知。子类尚未初始化，不能调用依赖子类字段的方法或假定实体已加入世界。
 * @param entity 正在构造的实体
 */
class EntityConstructingEvent(entity: Entity) : EntityEvent(entity)
