package cn.coostack.cooparticlesapi.mixin.events.server;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.entity.EntityTravelToDimensionEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.portal.DimensionTransition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 服务端玩家覆盖了实体的跨维度实现，不再调用基类方法。 */
@Mixin({Entity.class, ServerPlayer.class})
abstract class DimensionTravelMixin {
    /** 在传送副作用之前允许拒绝目标维度。 */
    @Inject(method = "changeDimension(Lnet/minecraft/world/level/portal/DimensionTransition;)Lnet/minecraft/world/entity/Entity;",
            at = @At("HEAD"), cancellable = true)
    private void beforeDimensionChange(DimensionTransition transition, CallbackInfoReturnable<Entity> cir) {
        Entity entity = (Entity) (Object) this;
        if (entity.isRemoved() || entity.level().isClientSide()) return;
        if (CooEventBus.call(new EntityTravelToDimensionEvent(entity, transition.newLevel().dimension())).isCancelled()) {
            cir.setReturnValue(null);
        }
    }
}
