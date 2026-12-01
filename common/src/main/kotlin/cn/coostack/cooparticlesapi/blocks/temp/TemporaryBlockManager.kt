package cn.coostack.cooparticlesapi.blocks.temp

import cn.coostack.cooparticlesapi.annotations.events.EventHandler
import cn.coostack.cooparticlesapi.annotations.events.EventListener
import cn.coostack.cooparticlesapi.event.events.server.ServerStoppedEvent
import cn.coostack.cooparticlesapi.event.events.world.server.ServerWorldPreTickEvent
import cn.coostack.cooparticlesapi.utils.builder.IPointsBuilder
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.ChunkPos
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.chunk.LevelChunk
import net.minecraft.world.level.chunk.storage.ChunkSerializer
import java.util.UUID

/**
 * 在服务端管理临时方块的替换顺序、到期和区块恢复。用 [start] 提交效果，或用 [cancel] 提前结束。
 * 只处理已加载的位置，逐批写入恢复快照后才修改世界。每个位置同一时间只接受一个效果。
 */
@EventListener
object TemporaryBlockManager {
    /** 替换和恢复使用同样的更新标志，保留客户端同步并限制邻接变更和掉落。 */
    private const val UPDATE_FLAGS = Block.UPDATE_CLIENTS or Block.UPDATE_KNOWN_SHAPE or Block.UPDATE_SUPPRESS_DROPS

    /** 各服务端维度的任务和未完成恢复的快照。 */
    private val levels = HashMap<ServerLevel, LevelState>()

    /**
     * 提交一次有序替换。未加载、超出高度、重复或被其他效果占用的位置会跳过。
     *
     * 示例为 `TemporaryBlockManager.start(level, spec)`。
     *
     * @param level 效果所在维度，必须在其服务端线程调用
     * @param spec 绝对坐标、目标状态与时间配置，目标状态不能创建方块实体
     * @return 可传给 [cancel] 的效果实例标识
     * @throws IllegalArgumentException 配置的目标状态会创建方块实体
     * @throws IllegalStateException 当调用线程有误或存档不可用时
     */
    fun start(level: ServerLevel, spec: TemporaryBlockSpec): UUID {
        check(level.server.isSameThread) { "临时方块必须在服务端线程提交" }
        require(!spec.replacementState.hasBlockEntity()) { "临时方块的目标状态不能包含方块实体" }
        val state = stateFor(level)
        val effectId = UUID.randomUUID()
        val positions = spec.positions.map { it.immutable() }.distinct()
        if (positions.isNotEmpty()) {
            state.jobs[effectId] = Job(spec.copy(positions = positions), level.gameTime)
        }
        return effectId
    }

    /**
     * 以 [origin] 为原点，按整数点的顺序提交临时替换，规则与接收 [TemporaryBlockSpec] 的重载一致。
     *
     * 示例为 `TemporaryBlockManager.start(level, origin, points, state, 80L, 2L)`。
     *
     * @param level 效果所在维度，必须在其服务端线程调用
     * @param origin 整数点偏移的世界坐标原点
     * @param points 按替换顺序排列的相对整数点
     * @param replacementState 临时状态，不可创建方块实体
     * @param durationTicks 每格从实际替换起持续的游戏刻数，必须大于零
     * @param stepIntervalTicks 相邻两格开始替换的间隔，必须大于等于零
     * @return 可传给 [cancel] 的效果实例标识
     * @throws IllegalArgumentException 时间配置或临时状态不合法时
     * @throws IllegalStateException 当调用线程有误或存档不可用时
     */
    fun start(
        level: ServerLevel,
        origin: BlockPos,
        points: IPointsBuilder,
        replacementState: BlockState,
        durationTicks: Long,
        stepIntervalTicks: Long,
    ): UUID = start(
        level,
        TemporaryBlockSpec(points.create().map { origin.offset(it) }, replacementState, durationTicks, stepIntervalTicks),
    )

    /**
     * 取消未执行步骤，并将该效果已经替换的方块安排在下一次维度更新时恢复。
     *
     * 示例为 `TemporaryBlockManager.cancel(level, effectId)`。
     *
     * @param level 效果所在维度，必须在其服务端线程调用
     * @param effectId [start] 返回的效果实例标识
     * @return 找到待执行的任务或恢复记录时返回 `true`
     * @throws IllegalStateException 当调用线程有误时
     */
    fun cancel(level: ServerLevel, effectId: UUID): Boolean {
        check(level.server.isSameThread) { "临时方块必须在服务端线程取消" }
        val state = levels[level] ?: return false
        val removed = state.jobs.remove(effectId) != null
        val positions = state.records.filterValues { entries -> entries.any { it.effectId == effectId } }.keys
        state.live.removeAll(positions)
        return removed || positions.isNotEmpty()
    }

    /** 区块开始卸载时结束该区块上的效果，留待下次载入后恢复。 */
    internal fun chunkUnloaded(level: ServerLevel, chunk: ChunkPos) {
        levels[level]?.live?.removeIf { ChunkPos.asLong(it) == chunk.toLong() }
    }

    /** 在世界处理本刻之前恢复已加载的位置，再推进当前效果。 */
    @EventHandler
    internal fun tick(event: ServerWorldPreTickEvent) {
        val level = event.world
        val state = stateFor(level)
        val now = level.gameTime
        restore(level, state, now)
        if (level.tickRateManager().runsNormally()) applyDue(level, state, now)
    }

    /** 清理进程内任务，尚未确认恢复的快照保留在世界存档中。 */
    @EventHandler
    internal fun stop(@Suppress("UNUSED_PARAMETER") event: ServerStoppedEvent) {
        levels.clear()
    }

    /** 启动后从快照接管记录，所有上次会话的记录均处于待恢复状态。 */
    private fun stateFor(level: ServerLevel): LevelState =
        levels.getOrPut(level) { LevelState(TemporaryBlockStorage.load(level)) }

    /** 批量预写本刻的原状态，并在提交成功后依次替换。 */
    private fun applyDue(level: ServerLevel, state: LevelState, now: Long) {
        val additions = LinkedHashMap<BlockPos, TemporaryBlockRecord>()
        val advances = LinkedHashMap<UUID, Int>()
        for ((id, job) in state.jobs) {
            if (job.nextTick > now) continue
            val spec = job.spec
            val end = if (spec.stepIntervalTicks == 0L) spec.positions.size else job.index + 1
            advances[id] = end
            for (index in job.index until end) {
                val pos = spec.positions[index]
                if (pos in state.records || pos in additions || level.isOutsideBuildHeight(pos)) continue
                val chunk = loadedChunk(level, pos) ?: continue
                val original = chunk.getBlockState(pos)
                if (original == spec.replacementState) continue
                additions[pos] = TemporaryBlockRecord(
                    id, level.dimension(), pos, original, spec.replacementState, now,
                    now + spec.durationTicks.coerceAtMost(Long.MAX_VALUE - now),
                    level.getBlockEntity(pos)?.saveWithFullMetadata(level.registryAccess()),
                )
            }
        }
        if (additions.isNotEmpty()) {
            TemporaryBlockStorage.save(level, state.records.values.flatten() + additions.values)
            additions.forEach { (pos, record) -> state.records[pos] = listOf(record) }
        }
        advances.forEach { (id, end) ->
            val job = state.jobs.getValue(id)
            job.index = end
            if (end == job.spec.positions.size) {
                state.jobs.remove(id)
            } else {
                job.nextTick = now + job.spec.stepIntervalTicks.coerceAtMost(Long.MAX_VALUE - now)
            }
        }
        additions.values.forEach { record ->
            val pos = record.pos
            val chunk = loadedChunk(level, pos) ?: return@forEach
            if (chunk.getBlockState(pos) != record.originalState) return@forEach
            // 将原库存留在快照中，避免容器拆除回调把相同物品再次掉落。
            if (record.originalBlockEntityNbt != null) level.removeBlockEntity(pos)
            if (level.setBlock(pos, record.replacementState, UPDATE_FLAGS)) {
                state.live.add(pos)
            } else if (chunk.getBlockState(pos) == record.originalState) {
                restoreBlockEntity(level, record)
            }
        }
    }

    /** 恢复后确认对应的区块已写盘，再提交去掉这些记录的快照。 */
    private fun restore(level: ServerLevel, state: LevelState, now: Long) {
        val completed = HashSet<BlockPos>()
        val chunks = LinkedHashSet<LevelChunk>()
        for ((pos, entries) in state.records) {
            val chunk = loadedChunk(level, pos)
            if (chunk == null) {
                state.live.remove(pos)
                continue
            }
            if (pos in state.live && now < entries.last().expiresAtGameTick) continue
            state.live.remove(pos)
            entries.asReversed().forEach { restoreIfCurrent(level, chunk, it) }
            completed.add(pos)
            chunks.add(chunk)
        }
        if (completed.isEmpty() || level.noSave()) return

        // 等待受影响区块的写入结果，避免区块仍存着临时状态时删除恢复快照。
        val chunkMap = level.chunkSource.chunkMap
        chunks.map { chunk -> chunkMap.write(chunk.pos, ChunkSerializer.write(level, chunk)) }.forEach { it.join() }
        chunkMap.flushWorker()
        TemporaryBlockStorage.save(level, state.records.filterKeys { it !in completed }.values.flatten())
        state.records.keys.removeAll(completed)
    }

    /** 仍为该效果设置的状态时恢复，保留后来发生的外部替换。 */
    private fun restoreIfCurrent(level: ServerLevel, chunk: LevelChunk, record: TemporaryBlockRecord) {
        val pos = record.pos
        val current = chunk.getBlockState(pos)
        if (current != record.replacementState) {
            if (current == record.originalState && chunk.getBlockEntity(pos) == null) restoreBlockEntity(level, record)
            return
        }
        val entity = loadBlockEntity(level, record)
        level.removeBlockEntity(pos)
        check(level.setBlock(pos, record.originalState, UPDATE_FLAGS)) { "无法恢复临时方块 ${pos.toShortString()}" }
        if (entity != null) installBlockEntity(level, pos, entity)
    }

    /** 原方块仍在且丢失方块实体时，将快照数据放回原位。 */
    private fun restoreBlockEntity(level: ServerLevel, record: TemporaryBlockRecord) {
        loadBlockEntity(level, record)?.let { installBlockEntity(level, record.pos, it) }
    }

    /** 安装原方块实体并通知区块与客户端。 */
    private fun installBlockEntity(level: ServerLevel, pos: BlockPos, entity: BlockEntity) {
        level.setBlockEntity(entity)
        entity.setChanged()
        level.chunkSource.blockChanged(pos)
    }

    /** 在写回状态前准备原方块实体，解码失败时保留替换状态和快照。 */
    private fun loadBlockEntity(level: ServerLevel, record: TemporaryBlockRecord): BlockEntity? =
        record.originalBlockEntityNbt?.let {
            checkNotNull(BlockEntity.loadStatic(record.pos, record.originalState, it.copy(), level.registryAccess())) {
                "无法读取临时方块 ${record.pos.toShortString()} 的原方块实体"
            }
        }

    /** 只查询已加载的区块，避免主动载入未触及的区块。 */
    private fun loadedChunk(level: ServerLevel, pos: BlockPos): LevelChunk? =
        level.chunkSource.getChunkNow(pos.x shr 4, pos.z shr 4)

    /**
     * 单维度内的运行状态。
     *
     * @param loaded 已从磁盘读取的恢复记录
     */
    private class LevelState(loaded: List<TemporaryBlockRecord>) {
        /** 尚有点位等待执行的效果。 */
        val jobs = LinkedHashMap<UUID, Job>()

        /** 按坐标索引的恢复记录，保留同位置的历史写入顺序。 */
        val records = loaded.groupBy { it.pos }.toMutableMap()

        /** 当前服务器会话成功应用且尚未退出区块的坐标。 */
        val live = HashSet<BlockPos>()
    }

    /**
     * 尚未处理完全部坐标的一次替换。
     *
     * @property spec 替换配置与绝对坐标快照
     * @property nextTick 下一步可执行的绝对游戏刻
     */
    private class Job(val spec: TemporaryBlockSpec, var nextTick: Long) {
        /** 还未执行的第一个坐标在配置中的索引。 */
        var index = 0
    }
}
