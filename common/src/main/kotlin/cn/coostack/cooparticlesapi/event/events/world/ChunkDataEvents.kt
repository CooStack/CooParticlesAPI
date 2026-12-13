package cn.coostack.cooparticlesapi.event.events.world

import cn.coostack.cooparticlesapi.event.api.CooEvent
import net.minecraft.nbt.CompoundTag
import net.minecraft.server.level.ChunkHolder
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.chunk.ChunkAccess
import net.minecraft.world.level.chunk.status.ChunkType

/**
 * 服务端区块序列化回调。可能在工作线程同步派发，不要访问世界状态、阻塞等待区块或跨线程持有参数。
 * [world] 在原型区块加载时可能为空；[chunk] 是本次处理的区块，[data] 是原始根标签而非副本。
 */
abstract class ChunkDataEvent(val world: ServerLevel?, val chunk: ChunkAccess, val data: CompoundTag) : CooEvent()

/**
 * [world] 的 [chunk] 已按 [type] 解码。修改 [data] 不会重新解析已读取的字段，也不会自动保存。
 * 读取自定义数据时可使用 `event.data.getString("example:owner")`。
 */
class ChunkDataLoadEvent(world: ServerLevel?, chunk: ChunkAccess, data: CompoundTag, val type: ChunkType) :
    ChunkDataEvent(world, chunk, data)

/**
 * [world] 的 [chunk] 已序列化、尚未提交写入。在当前回调内原位修改 [data]，例如
 * `event.data.putString("example:owner", owner)`；实际写入仍可能失败。
 */
class ChunkDataSaveEvent(world: ServerLevel, chunk: ChunkAccess, data: CompoundTag) : ChunkDataEvent(world, chunk, data)

/**
 * [world] 调度 [chunkPos]（压缩区块坐标）后，从 [oldTicketLevel] 变为 [newTicketLevel]。
 * [chunkHolder] 为更新后的持有者，移出范围时可能为空；同一游戏刻内可多次通知，不要据此请求区块。
 */
class ChunkTicketLevelUpdatedEvent(
    world: ServerLevel,
    val chunkPos: Long,
    val oldTicketLevel: Int,
    val newTicketLevel: Int,
    val chunkHolder: ChunkHolder?
) : ServerWorldEvent(world, world.server)
