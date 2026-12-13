package cn.coostack.cooparticlesapi

import cn.coostack.cooparticlesapi.event.CooEventBus
import cn.coostack.cooparticlesapi.event.events.world.VillagerTradesEvent
import cn.coostack.cooparticlesapi.event.events.world.WandererTradesEvent
import it.unimi.dsi.fastutil.ints.Int2ObjectMap
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap
import net.minecraft.core.RegistryAccess
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.entity.npc.VillagerProfession
import net.minecraft.world.entity.npc.VillagerTrades
import net.minecraft.world.entity.npc.VillagerTrades.ItemListing

/** 保留启动时其他模组已安装的普通交易表，每次重载从同一基线构建，避免累加。 */
object FabricTradeEvents {
    private var villagers: Map<VillagerProfession, Int2ObjectMap<Array<ItemListing>>>? = null
    private var wandering: Map<Int, Array<ItemListing>>? = null

    fun reload(access: RegistryAccess) {
        val base = villagers ?: VillagerTrades.TRADES.toMap().also { villagers = it }
        val pools = wandering ?: VillagerTrades.WANDERING_TRADER_TRADES.toMap().also { wandering = it }
        val updated = BuiltInRegistries.VILLAGER_PROFESSION.associateWith { profession ->
            val trades = (1..5).associateWith { base[profession]?.get(it)?.toMutableList() ?: mutableListOf() }.toMutableMap()
            CooEventBus.call(VillagerTradesEvent(profession, trades, access))
            Int2ObjectOpenHashMap<Array<ItemListing>>().apply {
                trades.forEach { (level, entries) -> put(level, entries.toTypedArray()) }
            }
        }
        val event = CooEventBus.call(WandererTradesEvent(pools[1].orEmpty().toMutableList(), pools[2].orEmpty().toMutableList(), access))
        VillagerTrades.TRADES.putAll(updated)
        VillagerTrades.WANDERING_TRADER_TRADES.put(1, event.genericTrades.toTypedArray())
        VillagerTrades.WANDERING_TRADER_TRADES.put(2, event.rareTrades.toTypedArray())
    }

    fun restore() {
        villagers?.let { original ->
            BuiltInRegistries.VILLAGER_PROFESSION.forEach { profession ->
                val table = original[profession]
                if (table == null) VillagerTrades.TRADES.remove(profession) else VillagerTrades.TRADES[profession] = table
            }
        }
        wandering?.let { VillagerTrades.WANDERING_TRADER_TRADES.putAll(it) }
        villagers = null
        wandering = null
    }
}
