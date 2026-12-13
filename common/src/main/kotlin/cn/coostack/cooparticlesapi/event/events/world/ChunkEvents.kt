package cn.coostack.cooparticlesapi.event.events.world

import cn.coostack.cooparticlesapi.event.api.CooEvent
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.level.ChunkPos
import net.minecraft.world.level.Level
import net.minecraft.world.level.chunk.LevelChunk

/** 两个逻辑侧的完整区块生命周期。只在回调内访问 [chunk]，不要同步等待 [world] 加载邻区块。 */
abstract class ChunkEvent(val world: Level, val chunk: LevelChunk) : CooEvent()

/** [world] 开始使用 [chunk]；[isNewChunk] 表示本次新生成，平台未提供该信息时为 null。 */
class ChunkLoadEvent(world: Level, chunk: LevelChunk, val isNewChunk: Boolean?) : ChunkEvent(world, chunk)

/** [world] 卸载 [chunk] 时通知，不应在回调中重新加载该区块。 */
class ChunkUnloadEvent(world: Level, chunk: LevelChunk) : ChunkEvent(world, chunk)

/** [world] 内 [player] 对 [pos] 的服务端跟踪变化，不代表客户端已收到数据。 */
abstract class ChunkTrackingEvent(val player: ServerPlayer, world: ServerLevel, val pos: ChunkPos) :
    ServerWorldEvent(world, world.server)

/** [world] 已把 [chunk] 加入 [player] 的待发送队列。 */
class ChunkWatchEvent(player: ServerPlayer, world: ServerLevel, val chunk: LevelChunk) :
    ChunkTrackingEvent(player, world, chunk.pos)

/** [world] 已向 [player] 发出 [chunk] 数据，不等待回执。 */
class ChunkSentEvent(player: ServerPlayer, world: ServerLevel, val chunk: LevelChunk) :
    ChunkTrackingEvent(player, world, chunk.pos)

/** [player] 即将停止跟踪 [world] 的 [pos]，区块可能已经不可用。 */
class ChunkUnwatchEvent(player: ServerPlayer, world: ServerLevel, pos: ChunkPos) :
    ChunkTrackingEvent(player, world, pos)
