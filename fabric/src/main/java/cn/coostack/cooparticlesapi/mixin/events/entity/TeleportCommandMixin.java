package cn.coostack.cooparticlesapi.mixin.events.entity;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.entity.EntityTeleportEvent;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalDoubleRef;
import net.minecraft.server.commands.TeleportCommand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 在原版边界校验之前修改参数，不接触私有的朝向类型。 */
@Mixin(TeleportCommand.class)
abstract class TeleportCommandMixin {
    /** 保留相对移动标志、旋转和后续命令处理。 */
    @Inject(method = "performTeleport(Lnet/minecraft/commands/CommandSourceStack;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/server/level/ServerLevel;DDDLjava/util/Set;FFLnet/minecraft/server/commands/TeleportCommand$LookAt;)V", at = @At("HEAD"), cancellable = true)
    private static void beforeTeleport(CallbackInfo ci, @Local(argsOnly = true) Entity entity,
            @Local(argsOnly = true, ordinal = 0) LocalDoubleRef x, @Local(argsOnly = true, ordinal = 1) LocalDoubleRef y,
            @Local(argsOnly = true, ordinal = 2) LocalDoubleRef z) {
        var event = CooEventBus.call(new EntityTeleportEvent.TeleportCommand(entity, new Vec3(x.get(), y.get(), z.get())));
        if (event.isCancelled()) {
            ci.cancel();
            return;
        }
        x.set(event.getTargetX());
        y.set(event.getTargetY());
        z.set(event.getTargetZ());
    }
}
