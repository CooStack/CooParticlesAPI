package cn.coostack.cooparticlesapi.mixin.events.server;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.entity.EntityConstructingEvent;
import cn.coostack.cooparticlesapi.event.events.entity.EntityMountEvent;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 补齐实体基类构造和骑乘关系变更通知。 */
@Mixin(Entity.class)
abstract class EntityRidingMixin {
    @Inject(method = "<init>(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/level/Level;)V", at = @At("RETURN"))
    private void afterBaseConstruction(CallbackInfo ci) {
        CooEventBus.call(new EntityConstructingEvent((Entity) (Object) this));
    }

    /** 通过原版骑乘检查后、移除旧载具前派发。 */
    @Inject(method = "startRiding(Lnet/minecraft/world/entity/Entity;Z)Z", cancellable = true,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;isPassenger()Z"))
    private void beforeMount(Entity vehicle, boolean force, CallbackInfoReturnable<Boolean> cir) {
        if (CooEventBus.call(new EntityMountEvent((Entity) (Object) this, vehicle, true)).isCancelled()) {
            cir.setReturnValue(false);
        }
    }

    /** 下车被拒绝时不能把骑乘者同时挂到另一个载具上。 */
    @Inject(method = "startRiding(Lnet/minecraft/world/entity/Entity;Z)Z", cancellable = true,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;stopRiding()V", shift = At.Shift.AFTER))
    private void checkDismounted(CallbackInfoReturnable<Boolean> cir) {
        if (((Entity) (Object) this).isPassenger()) cir.setReturnValue(false);
    }

    /** 无载具时的空操作不派发下车事件。 */
    @Inject(method = "removeVehicle()V", at = @At("HEAD"), cancellable = true)
    private void beforeDismount(CallbackInfo ci) {
        Entity rider = (Entity) (Object) this;
        Entity vehicle = rider.getVehicle();
        if (vehicle != null && CooEventBus.call(new EntityMountEvent(rider, vehicle, false)).isCancelled()) ci.cancel();
    }
}
