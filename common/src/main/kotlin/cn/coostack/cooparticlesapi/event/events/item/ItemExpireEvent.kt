package cn.coostack.cooparticlesapi.event.events.item

import cn.coostack.cooparticlesapi.event.events.entity.EntityEvent
import net.minecraft.world.entity.item.ItemEntity

/** 服务端掉落物即将自然消失；extraLife 为追加存活刻数，正数会延后消失。 */
class ItemExpireEvent(val itemEntity: ItemEntity, var extraLife: Int) : EntityEvent(itemEntity)
