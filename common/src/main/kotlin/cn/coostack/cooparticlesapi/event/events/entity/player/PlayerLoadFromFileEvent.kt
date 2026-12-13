package cn.coostack.cooparticlesapi.event.events.entity.player

import net.minecraft.world.entity.player.Player
import java.io.File

/** 玩家已应用存档数据；包括单人房主从世界数据读取的分支。 */
class PlayerLoadFromFileEvent(player: Player, directory: File, uuid: String) : PlayerFileEvent(player, directory, uuid)
