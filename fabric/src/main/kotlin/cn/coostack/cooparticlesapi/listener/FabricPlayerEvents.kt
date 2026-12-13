package cn.coostack.cooparticlesapi.listener

import cn.coostack.cooparticlesapi.event.CooEventBus
import cn.coostack.cooparticlesapi.event.events.entity.player.*
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents
import net.fabricmc.fabric.api.event.player.AttackBlockCallback
import net.fabricmc.fabric.api.event.player.UseItemCallback
import net.fabricmc.fabric.api.networking.v1.EntityTrackingEvents
import net.minecraft.world.InteractionResult
import net.minecraft.world.InteractionResultHolder

/** 在 Fabric 公共入口注册一次，不依赖客户端类。 */
object FabricPlayerEvents {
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
        AttackBlockCallback.EVENT.register { player, _, _, pos, face ->
            if (CooEventBus.call(PlayerAttackBlockEvent(player, pos, face)).isCancelled) {
                InteractionResult.FAIL
            } else InteractionResult.PASS
        }
        UseItemCallback.EVENT.register { player, _, hand ->
            val result = CooEventBus.call(PlayerUseItemEvent(player, hand)).result
            InteractionResultHolder(result, player.getItemInHand(hand))
        }
    }
}
