package cn.coostack.cooparticlesapi.event.events.entity.player

import cn.coostack.cooparticlesapi.event.api.EventCancelable
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.projectile.FishingHook
import net.minecraft.world.item.ItemStack

/** 战利品生成后、发放前派发。取消仍收回鱼钩并应用本次损耗，drops 只在同步回调中有效。 */
class ItemFishedEvent(player: Player, val hookEntity: FishingHook, val drops: MutableList<ItemStack>, rodDamage: Int) :
    PlayerEvent(player), EventCancelable {
    override var isCancelled = false
    var rodDamage = rodDamage.coerceAtLeast(0)
        set(value) { field = value.coerceAtLeast(0) }
}
