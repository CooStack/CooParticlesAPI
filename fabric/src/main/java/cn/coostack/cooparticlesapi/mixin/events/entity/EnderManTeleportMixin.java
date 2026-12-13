package cn.coostack.cooparticlesapi.mixin.events.entity;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.entity.EntityTeleportEvent;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** 在末影人完成落点筛选后派发。 */
@Mixin(EnderMan.class)
class EnderManTeleportMixin {
    /** 取消时走原版失败分支，不发出成功音效。 */
    @WrapOperation(method = "teleport(DDD)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/monster/EnderMan;randomTeleport(DDDZ)Z"))
    private boolean attempt(EnderMan entity, double x, double y, double z, boolean particles, Operation<Boolean> original) {
        var event = CooEventBus.call(new EntityTeleportEvent.EnderEntity(entity, new Vec3(x, y, z)));
        return !event.isCancelled() && original.call(entity, event.getTargetX(), event.getTargetY(), event.getTargetZ(), particles);
    }
}
