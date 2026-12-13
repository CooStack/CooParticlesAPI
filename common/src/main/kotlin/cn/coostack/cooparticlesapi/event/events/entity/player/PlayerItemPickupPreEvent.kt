package cn.coostack.cooparticlesapi.event.events.entity.player

import cn.coostack.cooparticlesapi.event.api.EventCancelable
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player

/** 服务端尝试拾取掉落物前，取消阻止本次拾取。 */
class PlayerItemPickupPreEvent(player: Player, val itemEntity: ItemEntity) : PlayerEvent(player), EventCancelable {
    override var isCancelled: Boolean = false
}
