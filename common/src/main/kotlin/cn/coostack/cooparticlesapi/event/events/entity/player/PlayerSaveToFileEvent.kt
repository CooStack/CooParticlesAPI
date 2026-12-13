package cn.coostack.cooparticlesapi.event.events.entity.player

import net.minecraft.world.entity.player.Player
import java.io.File

/** 原版替换玩家文件的调用已经返回，不提供磁盘持久化保证。 */
class PlayerSaveToFileEvent(player: Player, directory: File, uuid: String) : PlayerFileEvent(player, directory, uuid)
