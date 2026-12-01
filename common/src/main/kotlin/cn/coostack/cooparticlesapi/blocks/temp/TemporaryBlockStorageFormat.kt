package cn.coostack.cooparticlesapi.blocks.temp

import net.minecraft.core.BlockPos
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.IntTag
import net.minecraft.nbt.ListTag
import net.minecraft.nbt.LongArrayTag
import net.minecraft.nbt.LongTag
import net.minecraft.nbt.NbtOps
import net.minecraft.resources.ResourceKey
import net.minecraft.world.level.ChunkPos
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.state.BlockState
import java.util.UUID

/**
 * 版本化的临时方块存档格式。每个维度共享方块状态和效果标识调色板，每个区块保存坐标和时间基准。
 */
internal object TemporaryBlockStorageFormat {
    /** 当前存档格式版本。 */
    private const val VERSION = 1

    /** 坐标占最低 20 位，依次为区块内 X、区块内 Z 和有符号世界 Y。 */
    private const val POSITION_BITS = 20

    /** 每个相对游戏刻可占用的最大无符号 32 位数值。 */
    private const val TICK_MASK = 0xffffffffL

    /** 将同一维度的记录编码成区块数据和稀疏的附加信息。 */
    fun encode(dimension: ResourceKey<Level>, records: Collection<TemporaryBlockRecord>): CompoundTag {
        val states = LinkedHashMap<BlockState, Int>()
        val effects = LinkedHashMap<UUID, Int>()
        records.forEach { record ->
            require(record.dimension == dimension) { "临时方块记录属于其他维度" }
            require(record.pos.y in -2048..2047) { "临时方块 Y 坐标超出存档范围" }
            require(record.startedAtGameTick >= 0L && record.expiresAtGameTick >= record.startedAtGameTick) {
                "临时方块起止游戏刻无效"
            }
            states.getOrPut(record.originalState) { states.size }
            states.getOrPut(record.replacementState) { states.size }
            effects.getOrPut(record.effectId) { effects.size }
        }
        val stateBits = paletteBits(states.size)
        require(POSITION_BITS + 2 * stateBits + paletteBits(effects.size) <= Long.SIZE_BITS) {
            "临时方块调色板超出存档容量"
        }

        val statePalette = ListTag()
        states.keys.forEach { state -> statePalette.add(BlockState.CODEC.encodeStart(NbtOps.INSTANCE, state).orThrow) }
        val effectPalette = LongArray(effects.size * 2)
        effects.forEach { (effect, index) ->
            effectPalette[index * 2] = effect.mostSignificantBits
            effectPalette[index * 2 + 1] = effect.leastSignificantBits
        }
        val chunks = ListTag()
        records.groupBy { ChunkPos(it.pos) }.forEach { (chunk, entries) ->
            val timeBase = entries.minOf { it.startedAtGameTick }
            val packed = LongArray(entries.size * 2)
            val extras = ListTag()
            entries.forEachIndexed { index, record ->
                val pos = record.pos
                val local = (pos.x.toLong() and 15L) or
                    ((pos.z.toLong() and 15L) shl 4) or ((pos.y.toLong() and 4095L) shl 8)
                val original = states.getValue(record.originalState).toLong()
                val replacement = states.getValue(record.replacementState).toLong()
                val effect = effects.getValue(record.effectId).toLong()
                // 单值调色板无需在每条记录中占位。
                packed[index * 2] = local or (original shl POSITION_BITS) or
                    (replacement shl (POSITION_BITS + stateBits)) or
                    (effect shl (POSITION_BITS + 2 * stateBits))

                val startOffset = record.startedAtGameTick - timeBase
                val endOffset = record.expiresAtGameTick - timeBase
                val wideTime = endOffset > TICK_MASK
                if (!wideTime) packed[index * 2 + 1] = (startOffset shl Int.SIZE_BITS) or endOffset
                val blockEntity = record.originalBlockEntityNbt
                if (wideTime || blockEntity != null) {
                    extras.add(CompoundTag().apply {
                        putInt("Index", index)
                        if (wideTime) putLongArray("Time", longArrayOf(record.startedAtGameTick, record.expiresAtGameTick))
                        if (blockEntity != null) put("BlockEntity", blockEntity.copy())
                    })
                }
            }
            chunks.add(CompoundTag().apply {
                putLong("Pos", chunk.toLong())
                putLong("TimeBase", timeBase)
                putLongArray("Records", packed)
                if (extras.isNotEmpty()) put("Extras", extras)
            })
        }
        return CompoundTag().apply {
            putInt("Version", VERSION)
            put("States", statePalette)
            putLongArray("Effects", effectPalette)
            put("Chunks", chunks)
        }
    }

    /** 解码指定维度的记录，拒绝无效索引、负坐标编码溢出和不支持的版本。 */
    fun decode(tag: CompoundTag, dimension: ResourceKey<Level>): List<TemporaryBlockRecord> {
        require((tag["Version"] as? IntTag)?.asInt == VERSION) { "不支持的临时方块存档版本" }
        val states = tag.requiredList("States").map { BlockState.CODEC.parse(NbtOps.INSTANCE, it).orThrow }
        val effectWords = tag.requiredLongArray("Effects")
        require(effectWords.size % 2 == 0) { "临时方块效果标识数组长度无效" }
        val effects = List(effectWords.size / 2) { UUID(effectWords[it * 2], effectWords[it * 2 + 1]) }
        val stateBits = paletteBits(states.size)
        val effectBits = paletteBits(effects.size)
        val usedBits = POSITION_BITS + 2 * stateBits + effectBits
        require(usedBits <= Long.SIZE_BITS) { "临时方块调色板超出存档容量" }
        val stateMask = (1L shl stateBits) - 1L
        val effectMask = (1L shl effectBits) - 1L

        return buildList {
            val seenChunks = HashSet<Long>()
            tag.requiredList("Chunks").forEach { chunkTag ->
                require(chunkTag is CompoundTag) { "临时方块区块格式无效" }
                val chunkKey = chunkTag.requiredLong("Pos")
                require(seenChunks.add(chunkKey)) { "临时方块存档包含重复区块" }
                val chunk = ChunkPos(chunkKey)
                val timeBase = chunkTag.requiredLong("TimeBase")
                require(timeBase >= 0L) { "临时方块时间基准无效" }
                val packed = chunkTag.requiredLongArray("Records")
                require(packed.size % 2 == 0) { "临时方块记录数组长度无效" }
                val extras = HashMap<Int, CompoundTag>()
                if (chunkTag.contains("Extras")) {
                    chunkTag.requiredList("Extras").forEach { extra ->
                        require(extra is CompoundTag) { "临时方块附加数据格式无效" }
                        val index = (extra["Index"] as? IntTag)?.asInt
                        require(index != null && index in 0 until packed.size / 2 && extras.put(index, extra) == null) {
                            "临时方块附加数据索引无效"
                        }
                    }
                }
                for (index in 0 until packed.size / 2) {
                    val block = packed[index * 2]
                    require(usedBits == Long.SIZE_BITS || block ushr usedBits == 0L) { "临时方块记录包含未知位" }
                    val original = ((block ushr POSITION_BITS) and stateMask).toInt()
                    val replacement = ((block ushr (POSITION_BITS + stateBits)) and stateMask).toInt()
                    val effect = ((block ushr (POSITION_BITS + 2 * stateBits)) and effectMask).toInt()
                    require(original in states.indices && replacement in states.indices && effect in effects.indices) {
                        "临时方块调色板索引无效"
                    }
                    // 将最低 20 位中的 Y 符号位扩展回有符号整数。
                    val y = (block.toInt() shl (Int.SIZE_BITS - POSITION_BITS)) shr (Int.SIZE_BITS - 12)
                    val x = chunk.minBlockX + (block.toInt() and 15)
                    val z = chunk.minBlockZ + ((block.toInt() ushr 4) and 15)
                    val time = packed[index * 2 + 1]
                    val extra = extras[index]
                    val wideTime = extra?.takeIf { it.contains("Time") }?.requiredLongArray("Time")
                    require(wideTime == null || wideTime.size == 2) { "临时方块扩展时间格式无效" }
                    val start = wideTime?.get(0) ?: (timeBase + (time ushr Int.SIZE_BITS))
                    val end = wideTime?.get(1) ?: (timeBase + (time and TICK_MASK))
                    require(start >= timeBase && end >= start) { "临时方块起止游戏刻无效" }
                    val blockEntity = extra?.get("BlockEntity")
                    require(blockEntity == null || blockEntity is CompoundTag) { "临时方块实体 NBT 格式无效" }
                    add(TemporaryBlockRecord(
                        effects[effect], dimension, BlockPos(x, y, z), states[original], states[replacement],
                        start, end, (blockEntity as CompoundTag?)?.copy(),
                    ))
                }
            }
        }
    }

    /** 计算表示调色板最大下标所需的位宽。 */
    private fun paletteBits(size: Int): Int =
        if (size <= 1) 0 else Int.SIZE_BITS - (size - 1).countLeadingZeroBits()

    /** 读取必填列表，拒绝缺失或错误类型。 */
    private fun CompoundTag.requiredList(key: String): ListTag =
        requireNotNull(this[key] as? ListTag) { "临时方块存档的 $key 列表无效" }

    /** 读取必填长整数数组，拒绝缺失或错误类型。 */
    private fun CompoundTag.requiredLongArray(key: String): LongArray =
        requireNotNull(this[key] as? LongArrayTag) { "临时方块存档的 $key 数组无效" }.asLongArray

    /** 读取必填长整数，拒绝缺失或错误类型。 */
    private fun CompoundTag.requiredLong(key: String): Long =
        requireNotNull(this[key] as? LongTag) { "临时方块存档的 $key 字段无效" }.asLong
}
