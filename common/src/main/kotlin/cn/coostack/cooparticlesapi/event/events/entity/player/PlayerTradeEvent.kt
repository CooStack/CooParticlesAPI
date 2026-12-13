package cn.coostack.cooparticlesapi.event.events.entity.player

import net.minecraft.world.entity.npc.AbstractVillager
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.trading.MerchantOffer

/** 服务端与村民或流浪商人完成交易时触发。 */
class PlayerTradeEvent(
    player: Player,
    val offer: MerchantOffer,
    val villager: AbstractVillager
) : PlayerEvent(player)
