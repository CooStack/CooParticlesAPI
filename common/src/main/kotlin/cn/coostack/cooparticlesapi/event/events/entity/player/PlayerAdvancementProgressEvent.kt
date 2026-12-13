package cn.coostack.cooparticlesapi.event.events.entity.player

import net.minecraft.advancements.AdvancementHolder
import net.minecraft.advancements.AdvancementProgress
import net.minecraft.world.entity.player.Player

/** 玩家进度条件成功授予或撤销后的通知。 */
class PlayerAdvancementProgressEvent(
    player: Player,
    val advancement: AdvancementHolder,
    val progress: AdvancementProgress,
    val criterion: String,
    val granted: Boolean
) : PlayerEvent(player)
