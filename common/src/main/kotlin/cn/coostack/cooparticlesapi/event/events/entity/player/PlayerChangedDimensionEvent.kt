package cn.coostack.cooparticlesapi.event.events.entity.player

import net.minecraft.resources.ResourceKey
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level

/** 服务端切换维度后，提供来源和目标维度。 */
class PlayerChangedDimensionEvent(
    player: Player,
    val from: ResourceKey<Level>,
    val to: ResourceKey<Level>
) : PlayerEvent(player)
