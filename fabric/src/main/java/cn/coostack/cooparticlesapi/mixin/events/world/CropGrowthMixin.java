package cn.coostack.cooparticlesapi.mixin.events.world;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.block.CropGrowEvent;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(CropBlock.class)
abstract class CropGrowthMixin {
    @ModifyExpressionValue(method = "randomTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextInt(I)I"))
    private int before(int roll, BlockState state, ServerLevel world, BlockPos pos) {
        Boolean grow = CooEventBus.call(new CropGrowEvent.Pre(world, pos, state)).getResult();
        return grow == null ? roll : grow ? 0 : 1;
    }

    @ModifyExpressionValue(method = "randomTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z"))
    private boolean after(boolean changed, BlockState state, ServerLevel world, BlockPos pos) {
        CooEventBus.call(new CropGrowEvent.Post(world, pos, state, world.getBlockState(pos)));
        return changed;
    }
}
