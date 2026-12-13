package cn.coostack.cooparticlesapi.event.events.entity.player

import cn.coostack.cooparticlesapi.event.api.EventCancelable
import net.minecraft.network.chat.Component
import net.minecraft.world.entity.player.Player

/** 服务器对在线玩家的管理员权限变更，可在写入前取消。 */
class PermissionsChangedEvent(player: Player, val newLevel: Int, val oldLevel: Int) : PlayerEvent(player), EventCancelable {
    override var isCancelled = false
}

/** 队伍装饰前的玩家显示名。 */
class PlayerNameFormatEvent(player: Player, val username: Component, var displayName: Component = username) : PlayerEvent(player)

/** 玩家列表名称，保留空值时使用客户端默认名称。 */
class PlayerTabListNameFormatEvent(player: Player, var displayName: Component?) : PlayerEvent(player)

/** 允许飞行的玩家免疫摔落伤害时发出的通知。 */
class PlayerFlyableFallEvent(player: Player, var distance: Float, var multiplier: Float) : PlayerEvent(player)
