package cn.coostack.cooparticlesapi.listener

import cn.coostack.cooparticlesapi.CooParticlesConstants
import cn.coostack.cooparticlesapi.event.CooEventBus
import cn.coostack.cooparticlesapi.event.events.entity.EntityTeleportEvent
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.event.entity.EntityTeleportEvent as NativeTeleport

/** 单一原生父类订阅，避免与子类型重复派发。 */
@EventBusSubscriber(modid = CooParticlesConstants.MOD_ID)
object NeoTeleportEvents {
    /** 只转发已知的五种来源，取消时不写回无效目标。 */
    @SubscribeEvent
    fun teleport(event: NativeTeleport) {
        val target = event.target
        val mapped = when (event) {
            is NativeTeleport.TeleportCommand -> EntityTeleportEvent.TeleportCommand(event.entity, target)
            is NativeTeleport.SpreadPlayersCommand -> EntityTeleportEvent.SpreadPlayersCommand(event.entity, target)
            is NativeTeleport.ChorusFruit -> EntityTeleportEvent.ChorusFruit(event.entityLiving, target)
            is NativeTeleport.EnderEntity -> EntityTeleportEvent.EnderEntity(event.entityLiving, target)
            is NativeTeleport.EnderPearl -> EntityTeleportEvent.EnderPearl(
                event.player, target, event.pearlEntity, event.attackDamage, event.hitResult
            )
            else -> return
        }
        if (CooEventBus.call(mapped).isCancelled) {
            event.isCanceled = true
            return
        }
        event.targetX = mapped.targetX
        event.targetY = mapped.targetY
        event.targetZ = mapped.targetZ
        if (mapped is EntityTeleportEvent.EnderPearl && event is NativeTeleport.EnderPearl) {
            event.attackDamage = mapped.attackDamage
        }
    }
}
