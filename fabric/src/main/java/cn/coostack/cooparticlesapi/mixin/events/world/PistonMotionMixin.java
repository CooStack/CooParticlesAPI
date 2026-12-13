package cn.coostack.cooparticlesapi.mixin.events.world;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.block.PistonPostEvent;
import cn.coostack.cooparticlesapi.event.events.block.PistonPreEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 分别在伸出和收回分支通过供电检查后派发，避免黏性活塞二次移动重复通知。 */
@Mixin(PistonBaseBlock.class)
abstract class PistonMotionMixin {
    /** 仅首次移动或首次读取前方方块实体对应动作开始。 */
    @Inject(method = "triggerEvent(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;II)Z", at = {
            @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/piston/PistonBaseBlock;moveBlocks(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;Z)Z", ordinal = 0),
            @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;getBlockEntity(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/entity/BlockEntity;", ordinal = 0)
    }, cancellable = true, require = 2)
    private void beforeMotion(BlockState state, Level world, BlockPos pos, int action, int data, CallbackInfoReturnable<Boolean> cir) {
        if (CooEventBus.call(new PistonPreEvent(world, pos, state.getValue(DirectionalBlock.FACING), action == 0)).isCancelled()) {
            cir.setReturnValue(false);
        }
    }

    /** 未能移动时不会到达最后的成功返回点。 */
    @Inject(method = "triggerEvent(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;II)Z", at = @At("TAIL"))
    private void afterMotion(BlockState state, Level world, BlockPos pos, int action, int data, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ()) CooEventBus.call(new PistonPostEvent(world, pos, state.getValue(DirectionalBlock.FACING), action == 0));
    }
}
