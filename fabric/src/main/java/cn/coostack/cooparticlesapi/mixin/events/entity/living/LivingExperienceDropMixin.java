package cn.coostack.cooparticlesapi.mixin.events.entity.living;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.entity.living.LivingExperienceDropEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** 仅改写通过原版掉落条件后的经验数量。 */
@Mixin(LivingEntity.class)
abstract class LivingExperienceDropMixin {
    @Shadow protected Player lastHurtByPlayer;

    @ModifyArg(method = "dropExperience(Lnet/minecraft/world/entity/Entity;)V", index = 2,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ExperienceOrb;award(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/phys/Vec3;I)V"))
    private int adjustExperienceDrop(int amount) {
        var event = CooEventBus.call(new LivingExperienceDropEvent(
                (LivingEntity) (Object) this, lastHurtByPlayer, amount, amount));
        return event.isCancelled() ? 0 : event.getDroppedExperience();
    }
}
