package cn.coostack.cooparticlesapi.event.events.entity.player

import cn.coostack.cooparticlesapi.event.api.EventCancelable
import net.minecraft.core.BlockPos
import net.minecraft.resources.ResourceKey
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level

/** 服务端变更重生点前，空坐标表示清除，forced 表示强制重生；可取消。 */
class PlayerSetSpawnEvent(
    player: Player,
    val dimension: ResourceKey<Level>,
    val pos: BlockPos?,
    val forced: Boolean
) : PlayerEvent(player), EventCancelable {
    override var isCancelled: Boolean = false
}
