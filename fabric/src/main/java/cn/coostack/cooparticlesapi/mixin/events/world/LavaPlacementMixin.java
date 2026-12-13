package cn.coostack.cooparticlesapi.mixin.events.world;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.block.FluidPlaceBlockEvent;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.LavaFluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LavaFluid.class)
abstract class LavaPlacementMixin {
    @WrapOperation(method = "randomTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z"))
    private boolean ignite(Level world, BlockPos pos, BlockState state, Operation<Boolean> original, Level level, BlockPos source) {
        var event = CooEventBus.call(new FluidPlaceBlockEvent(world, pos, source, world.getBlockState(pos), state));
        return original.call(world, pos, event.getResultingState());
    }

    @WrapOperation(method = "spreadTo", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/LevelAccessor;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z"))
    private boolean stone(LevelAccessor world, BlockPos pos, BlockState state, int flags, Operation<Boolean> original) {
        var event = CooEventBus.call(new FluidPlaceBlockEvent(world, pos, pos, world.getBlockState(pos), state));
        return original.call(world, pos, event.getResultingState(), flags);
    }
}
