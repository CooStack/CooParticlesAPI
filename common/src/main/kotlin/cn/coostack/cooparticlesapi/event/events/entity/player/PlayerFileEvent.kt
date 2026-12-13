package cn.coostack.cooparticlesapi.event.events.entity.player

import net.minecraft.world.entity.player.Player
import java.io.File

/** 玩家数据读写通知。目录是玩家数据目录，UUID 为文件名前缀，不含扩展名。 */
abstract class PlayerFileEvent(player: Player, val playerDirectory: File, val playerUUID: String) : PlayerEvent(player) {
    /** 只构造辅助文件路径，不读写原版数据。 */
    fun getPlayerFile(suffix: String): File {
        require(suffix.isNotBlank() && !suffix.equals("dat", true) && '/' !in suffix && '\\' !in suffix)
        return File(playerDirectory, "$playerUUID.$suffix")
    }
}
