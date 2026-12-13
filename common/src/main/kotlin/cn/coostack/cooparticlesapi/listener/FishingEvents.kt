package cn.coostack.cooparticlesapi.listener

import cn.coostack.cooparticlesapi.event.CooEventBus
import cn.coostack.cooparticlesapi.event.events.entity.player.ItemFishedEvent
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.projectile.FishingHook
import net.minecraft.world.item.ItemStack

/** 两端均使用本次战利品列表，不缓存上次收竿结果。 */
object FishingEvents {
    @JvmStatic
    fun caught(player: Player, hook: FishingHook, drops: MutableList<ItemStack>, damage: Int): ItemFishedEvent =
        CooEventBus.call(ItemFishedEvent(player, hook, drops, damage))
}
