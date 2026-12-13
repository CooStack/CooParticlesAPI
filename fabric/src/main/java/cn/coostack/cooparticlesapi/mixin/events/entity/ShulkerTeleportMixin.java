package cn.coostack.cooparticlesapi.mixin.events.entity;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.entity.EntityTeleportEvent;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** 只处理已有附着面的候选方块。 */
@Mixin(Shulker.class)
class ShulkerTeleportMixin {
    /** 取消后让原版继续下一个候选点；改写时保留原附着面。 */
    @WrapOperation(method = "teleportSomewhere()Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/monster/Shulker;findAttachableSurface(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/core/Direction;"))
    private Direction candidate(Shulker shulker, BlockPos pos, Operation<Direction> original, @Local(index = 3) LocalRef<BlockPos> destination) {
        var face = original.call(shulker, pos);
        if (face == null) return null;
        var event = CooEventBus.call(new EntityTeleportEvent.EnderEntity(shulker, Vec3.atLowerCornerOf(pos)));
        if (event.isCancelled()) return null;
        destination.set(BlockPos.containing(event.getTarget()));
        return face;
    }
}
