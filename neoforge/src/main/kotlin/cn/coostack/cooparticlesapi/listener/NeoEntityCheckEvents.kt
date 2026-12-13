package cn.coostack.cooparticlesapi.listener

import cn.coostack.cooparticlesapi.CooParticlesConstants
import cn.coostack.cooparticlesapi.event.CooEventBus
import cn.coostack.cooparticlesapi.event.events.entity.EntityEnteringSectionEvent
import cn.coostack.cooparticlesapi.event.events.entity.EntityInvulnerabilityCheckEvent
import cn.coostack.cooparticlesapi.event.events.entity.EntitySizeEvent
import cn.coostack.cooparticlesapi.event.events.entity.XpOrbTargetingEvent
import cn.coostack.cooparticlesapi.event.events.entity.living.LivingGetProjectileEvent
import cn.coostack.cooparticlesapi.event.events.entity.living.LivingSwapHandsEvent
import cn.coostack.cooparticlesapi.event.events.entity.living.LivingUseTotemEvent
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.event.entity.EntityEvent.EnteringSection
import net.neoforged.neoforge.event.entity.EntityEvent.Size
import net.neoforged.neoforge.entity.XpOrbTargetingEvent as OrbTarget
import net.neoforged.neoforge.event.entity.EntityInvulnerabilityCheckEvent as NativeCheck
import net.neoforged.neoforge.event.entity.living.LivingGetProjectileEvent as NativeProjectile
import net.neoforged.neoforge.event.entity.living.LivingSwapItemsEvent.Hands
import net.neoforged.neoforge.event.entity.living.LivingUseTotemEvent as NativeTotem

@EventBusSubscriber(modid = CooParticlesConstants.MOD_ID)
object NeoEntityCheckEvents {
    @JvmStatic @SubscribeEvent
    fun target(event: OrbTarget) {
        event.followingPlayer = CooEventBus.call(XpOrbTargetingEvent(event.xpOrb, event.scanDistance, event.followingPlayer)).followingPlayer
    }

    @JvmStatic @SubscribeEvent
    fun size(event: Size) {
        event.newSize = CooEventBus.call(EntitySizeEvent(event.entity, event.pose, event.oldSize, event.newSize)).newSize
    }

    @JvmStatic @SubscribeEvent
    fun section(event: EnteringSection) {
        CooEventBus.call(EntityEnteringSectionEvent(event.entity, event.packedOldPos, event.packedNewPos))
    }

    @JvmStatic @SubscribeEvent
    fun check(event: NativeCheck) {
        event.isInvulnerable = CooEventBus.call(EntityInvulnerabilityCheckEvent(
            event.entity, event.source, event.originalInvulnerability, event.isInvulnerable
        )).isInvulnerable
    }

    @JvmStatic @SubscribeEvent
    fun totem(event: NativeTotem) {
        if (CooEventBus.call(LivingUseTotemEvent(event.entity, event.source, event.totem, event.handHolding)).isCancelled) {
            event.isCanceled = true
        }
    }

    @JvmStatic @SubscribeEvent
    fun swap(event: Hands) {
        val result = CooEventBus.call(LivingSwapHandsEvent(event.entity, event.itemSwappedToMainHand, event.itemSwappedToOffHand))
        if (result.isCancelled) {
            event.isCanceled = true
            return
        }
        event.itemSwappedToMainHand = result.itemSwappedToMainHand
        event.itemSwappedToOffHand = result.itemSwappedToOffHand
    }

    @JvmStatic @SubscribeEvent
    fun projectile(event: NativeProjectile) {
        event.projectileItemStack = CooEventBus.call(LivingGetProjectileEvent(
            event.entity, event.projectileWeaponItemStack, event.projectileItemStack
        )).projectileItemStack
    }
}
