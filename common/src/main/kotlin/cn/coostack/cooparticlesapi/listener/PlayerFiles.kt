package cn.coostack.cooparticlesapi.listener

import cn.coostack.cooparticlesapi.event.CooEventBus
import cn.coostack.cooparticlesapi.event.events.entity.player.PlayerLoadFromFileEvent
import cn.coostack.cooparticlesapi.event.events.entity.player.PlayerSaveToFileEvent
import net.minecraft.world.entity.player.Player
import java.io.File

/** 只转发平台已完成的读写操作，不主动触发保存或加载。 */
object PlayerFiles {
    @JvmStatic
    fun loaded(player: Player, directory: File, uuid: String) {
        CooEventBus.call(PlayerLoadFromFileEvent(player, directory, uuid))
    }

    @JvmStatic
    fun saved(player: Player, directory: File, uuid: String) {
        CooEventBus.call(PlayerSaveToFileEvent(player, directory, uuid))
    }
}
