package cn.coostack.cooparticlesapi.event.events.entity.player

import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.player.Player.BedSleepingProblem

/** 服务端入睡检查。problem 为空表示允许入睡；不能回滚先前已发生的出生点变更。 */
class CanPlayerSleepEvent(player: ServerPlayer, val pos: BlockPos, val vanillaProblem: BedSleepingProblem?, var problem: BedSleepingProblem?) : PlayerEvent(player)
