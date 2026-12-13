package cn.coostack.cooparticlesapi.mixin.events.entity;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.entity.EntityTeleportEvent;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.commands.SpreadPlayersCommand;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.RelativeMovement;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Set;

/** 逐个拦截分散命令，不停止其他实体的分配。 */
@Mixin(SpreadPlayersCommand.class)
abstract class SpreadPlayersMixin {
    /** 仅替换最终落点，保留原版距离统计。 */
    @WrapOperation(method = "setPlayerPositions(Ljava/util/Collection;Lnet/minecraft/server/level/ServerLevel;[Lnet/minecraft/server/commands/SpreadPlayersCommand$Position;IZ)D",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;teleportTo(Lnet/minecraft/server/level/ServerLevel;DDDLjava/util/Set;FF)Z"))
    private static boolean spread(Entity entity, ServerLevel level, double x, double y, double z,
                                  Set<RelativeMovement> flags, float yaw, float pitch, Operation<Boolean> original) {
        var event = CooEventBus.call(new EntityTeleportEvent.SpreadPlayersCommand(entity, new Vec3(x, y, z)));
        return !event.isCancelled() && original.call(entity, level, event.getTargetX(), event.getTargetY(), event.getTargetZ(), flags, yaw, pitch);
    }
}
