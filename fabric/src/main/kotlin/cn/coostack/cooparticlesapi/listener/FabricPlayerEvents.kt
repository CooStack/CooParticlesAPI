package cn.coostack.cooparticlesapi.listener

import cn.coostack.cooparticlesapi.event.CooEventBus
import cn.coostack.cooparticlesapi.event.events.entity.player.*
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents
import cn.coostack.cooparticlesapi.event.events.entity.player.PlayerUseBlockEvent.Decision
import net.fabricmc.fabric.api.event.player.UseItemCallback
import net.fabricmc.fabric.api.networking.v1.EntityTrackingEvents
import net.minecraft.world.InteractionResult
import net.minecraft.world.InteractionResultHolder
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket
import net.minecraft.world.entity.player.Player

/** 在 Fabric 公共入口注册一次，不依赖客户端类。 */
object FabricPlayerEvents {
    /** 由客户端开始方法与服务端请求入口分别调用一次。 */
    @JvmStatic
    fun attack(player: Player, pos: BlockPos, face: Direction): PlayerAttackBlockEvent =
        CooEventBus.call(PlayerAttackBlockEvent(player, pos, face))

    /** 原版已满足执行条件时，仅明确禁止或取消能跳过操作。 */
    @JvmStatic
    fun permitted(event: PlayerAttackBlockEvent, block: Boolean): Boolean =
        !event.isCancelled && (if (block) event.useBlock else event.useItem) != Decision.DENY

    /** 停止和中止只检查整次取消，不额外执行工具或方块逻辑。 */
    @JvmStatic
    fun cancelMining(player: Player, pos: BlockPos, face: Direction, packet: ServerboundPlayerActionPacket.Action): Boolean {
        val action = when (packet) {
            ServerboundPlayerActionPacket.Action.STOP_DESTROY_BLOCK -> PlayerMiningEvent.Action.STOP
            ServerboundPlayerActionPacket.Action.ABORT_DESTROY_BLOCK -> PlayerMiningEvent.Action.ABORT
            else -> return false
        }
        return CooEventBus.call(PlayerMiningEvent(player, pos, face, action)).isCancelled
    }

    /** 取消本次后续检查时，客户端仍视为正在挖掘。 */
    @JvmStatic
    fun cancelHold(player: Player, pos: BlockPos, face: Direction): Boolean {
        val event = CooEventBus.call(PlayerMiningEvent(player, pos, face, PlayerMiningEvent.Action.CLIENT_HOLD))
        return event.isCancelled || event.useItem == Decision.DENY
    }

    fun register() {
        ServerPlayerEvents.COPY_FROM.register { old, new, alive ->
            CooEventBus.call(PlayerCloneEvent(new, old, !alive))
        }
        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register { player, from, to ->
            CooEventBus.call(PlayerChangedDimensionEvent(player, from.dimension(), to.dimension()))
        }
        EntityTrackingEvents.START_TRACKING.register { entity, player ->
            CooEventBus.call(PlayerStartTrackingEvent(player, entity))
        }
        EntityTrackingEvents.STOP_TRACKING.register { entity, player ->
            CooEventBus.call(PlayerStopTrackingEvent(player, entity))
        }
        UseItemCallback.EVENT.register { player, _, hand ->
            val result = CooEventBus.call(PlayerUseItemEvent(player, hand)).result
            InteractionResultHolder(result, player.getItemInHand(hand))
        }
    }
}
