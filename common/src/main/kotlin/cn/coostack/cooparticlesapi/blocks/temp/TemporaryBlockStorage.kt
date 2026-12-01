package cn.coostack.cooparticlesapi.blocks.temp

import cn.coostack.cooparticlesapi.CooParticlesConstants
import net.minecraft.nbt.NbtAccounter
import net.minecraft.nbt.NbtIo
import net.minecraft.resources.ResourceKey
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.Level
import net.minecraft.world.level.dimension.DimensionType
import net.minecraft.world.level.storage.LevelResource
import java.io.IOException
import java.nio.channels.FileChannel
import java.nio.file.Files
import java.nio.file.NoSuchFileException
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.nio.file.StandardOpenOption

/**
 * 读写每个维度的临时方块快照。调用方在服务端线程按顺序读写同一维度。
 */
object TemporaryBlockStorage {
    /**
     * 从世界存档读取指定维度的记录。记录按区块归组，同一区块内保留写入顺序。
     *
     * 示例：`val records = TemporaryBlockStorage.load(level)`。
     *
     * @param level 快照所在的服务端维度
     * @return 已保存的临时方块记录，首次使用时为空
     * @throws IOException 文件无法读取时抛出
     * @throws IllegalArgumentException 格式或版本无效时抛出
     * @throws IllegalStateException 方块状态无法解码时抛出
     */
    @Throws(IOException::class)
    fun load(level: ServerLevel): List<TemporaryBlockRecord> =
        read(storagePath(level), level.dimension())

    /**
     * 将完整快照同步写盘并原子替换旧文件。
     *
     * 示例：`TemporaryBlockStorage.save(level, records)`。准备替换方块时应先保存包含原状态的快照。
     *
     * @param level 快照所在的服务端维度
     * @param records 此维度的全部待恢复记录。空集合表示写入一个空快照。
     * @throws IOException 写盘或原子替换失败时抛出
     * @throws IllegalArgumentException 记录维度、坐标或时间不合法时抛出
     */
    @Throws(IOException::class)
    fun save(level: ServerLevel, records: Collection<TemporaryBlockRecord>) =
        write(storagePath(level), level.dimension(), records)

    /** 已存在的文件读取失败时将异常交给调用方处理。 */
    internal fun read(path: Path, dimension: ResourceKey<Level>): List<TemporaryBlockRecord> {
        val input = try {
            Files.newInputStream(path)
        } catch (_: NoSuchFileException) {
            return emptyList()
        }
        return input.use {
            TemporaryBlockStorageFormat.decode(NbtIo.readCompressed(it, NbtAccounter.unlimitedHeap()), dimension)
        }
    }

    /** 在同一目录准备并刷盘临时文件，以便原子替换。 */
    internal fun write(path: Path, dimension: ResourceKey<Level>, records: Collection<TemporaryBlockRecord>) {
        val tag = TemporaryBlockStorageFormat.encode(dimension, records)
        val target = path.toAbsolutePath()
        val directory = Files.createDirectories(target.parent)
        val temporary = Files.createTempFile(directory, target.fileName.toString(), ".tmp")
        try {
            NbtIo.writeCompressed(tag, temporary)
            FileChannel.open(temporary, StandardOpenOption.WRITE).use { it.force(true) }
            Files.move(temporary, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
        } finally {
            Files.deleteIfExists(temporary)
        }
    }

    /** 使用原版维度目录规则，避免不同维度的快照互相覆盖。 */
    private fun storagePath(level: ServerLevel): Path {
        val root = level.server.getWorldPath(LevelResource.ROOT)
        return DimensionType.getStorageFolder(level.dimension(), root)
            .resolve("data")
            .resolve("${CooParticlesConstants.MOD_ID}_temporary_blocks.dat")
    }
}
