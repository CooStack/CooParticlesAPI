package cn.coostack.cooparticlesapi.mixin.events.server;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.entity.EntityStruckByLightningEvent;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** 对闪电范围内的每个目标分别处理取消。 */
@Mixin(LightningBolt.class)
abstract class LightningStrikeMixin {
    @WrapOperation(method = "tick()V", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;thunderHit(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LightningBolt;)V"))
    private void beforeStrike(Entity entity, ServerLevel level, LightningBolt bolt, Operation<Void> original) {
        if (!CooEventBus.call(new EntityStruckByLightningEvent(entity, bolt)).isCancelled()) {
            original.call(entity, level, bolt);
        }
    }
}
