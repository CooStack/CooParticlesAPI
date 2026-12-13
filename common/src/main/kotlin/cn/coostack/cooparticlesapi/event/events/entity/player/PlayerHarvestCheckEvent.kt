package cn.coostack.cooparticlesapi.event.events.entity.player

import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.block.state.BlockState

/** 检查工具是否满足采集要求，可改写最终判定。 */
class PlayerHarvestCheckEvent(player: Player, val state: BlockState, var canHarvest: Boolean) : PlayerEvent(player)
