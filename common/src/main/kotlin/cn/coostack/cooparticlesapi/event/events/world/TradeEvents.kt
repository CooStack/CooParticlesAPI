package cn.coostack.cooparticlesapi.event.events.world

import cn.coostack.cooparticlesapi.event.api.CooEvent
import net.minecraft.core.RegistryAccess
import net.minecraft.world.entity.npc.VillagerProfession
import net.minecraft.world.entity.npc.VillagerTrades.ItemListing

/** 服务端重建 [type] 交易表时按等级修改 [trades]。仅在回调内使用当前 [registryAccess]。 */
class VillagerTradesEvent(
    val type: VillagerProfession, val trades: MutableMap<Int, MutableList<ItemListing>>, val registryAccess: RegistryAccess
) : CooEvent()

/** 在当前 [registryAccess] 下修改流浪商人的 [genericTrades] 与 [rareTrades] 候选池，不更新已生成的报价。 */
class WandererTradesEvent(
    val genericTrades: MutableList<ItemListing>, val rareTrades: MutableList<ItemListing>, val registryAccess: RegistryAccess
) : CooEvent()
