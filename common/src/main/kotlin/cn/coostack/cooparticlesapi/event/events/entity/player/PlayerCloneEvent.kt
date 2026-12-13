package cn.coostack.cooparticlesapi.event.events.entity.player

import net.minecraft.world.entity.player.Player

/** 服务端复制玩家数据；original 为旧玩家，wasDeath 表示因死亡重生。 */
class PlayerCloneEvent(player: Player, val original: Player, val wasDeath: Boolean) : PlayerEvent(player)
