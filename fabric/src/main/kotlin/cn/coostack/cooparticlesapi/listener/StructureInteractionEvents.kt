package cn.coostack.cooparticlesapi.listener

import cn.coostack.cooparticlesapi.event.CooEventBus
import cn.coostack.cooparticlesapi.event.events.entity.player.PlayerUseBlockEvent
import cn.coostack.cooparticlesapi.event.events.entity.player.PlayerUseEntityEvent
import cn.coostack.cooparticlesapi.event.events.entity.player.PlayerUseEntityAtEvent
import cn.coostack.cooparticlesapi.event.events.entity.player.PlayerLeftClickEmptyEvent
import cn.coostack.cooparticlesapi.event.events.entity.player.PlayerRightClickEmptyEvent
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.BlockHitResult
import cn.coostack.cooparticlesapi.event.events.entity.player.PlayerUseBlockEvent.Decision
import net.fabricmc.fabric.api.event.player.UseEntityCallback

/** Fabric 原生交互转发到公共事件，两端均由 Fabric 控制调用线程。 */
object StructureInteractionEvents {
    /** 仅在模组公共初始化调用一次。 */
    fun register() {
        UseEntityCallback.EVENT.register { player, _, hand, entity, hit ->
            val event = if (hit == null) PlayerUseEntityEvent(player, hand, entity)
            else PlayerUseEntityAtEvent(player, hand, entity, hit.location.subtract(entity.position()))
            CooEventBus.call(event).result
        }
    }

    @JvmStatic
    fun block(player: Player, hand: InteractionHand, hit: BlockHitResult): PlayerUseBlockEvent =
        CooEventBus.call(PlayerUseBlockEvent(player, hand, hit))

    /** 原版局部变量表示跳过分支，因此与允许判定相反。 */
    @JvmStatic
    fun skip(decision: Decision, vanilla: Boolean): Boolean = when (decision) {
        Decision.DEFAULT -> vanilla
        Decision.ALLOW -> false
        Decision.DENY -> true
    }

    @JvmStatic
    fun leftEmpty(player: Player) {
        CooEventBus.call(PlayerLeftClickEmptyEvent(player))
    }

    @JvmStatic
    fun rightEmpty(player: Player, hand: InteractionHand, empty: Boolean, hit: HitResult?) {
        if (empty && (hit == null || hit.type == HitResult.Type.MISS)) {
            CooEventBus.call(PlayerRightClickEmptyEvent(player, hand))
        }
    }
}
