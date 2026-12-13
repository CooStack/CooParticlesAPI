package cn.coostack.cooparticlesapi.listener

import cn.coostack.cooparticlesapi.CooParticlesConstants
import cn.coostack.cooparticlesapi.event.CooEventBus
import cn.coostack.cooparticlesapi.event.events.entity.living.LivingExperienceDropEvent
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent as NativeDrop

/** 保留原始值与此前监听器修改后的经验值，由原生钩子处理取消。 */
@EventBusSubscriber(modid = CooParticlesConstants.MOD_ID)
object NeoLivingExperienceEvents {
    @JvmStatic @SubscribeEvent
    fun drop(event: NativeDrop) {
        val result = CooEventBus.call(
            LivingExperienceDropEvent(event.entity, event.attackingPlayer, event.originalExperience, event.droppedExperience)
        )
        event.droppedExperience = result.droppedExperience
        if (result.isCancelled) event.isCanceled = true
    }
}
