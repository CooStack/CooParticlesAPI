package cn.coostack.cooparticlesapi.mixin.events.world;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.block.CreateFluidSourceEvent;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FlowingFluid.class)
abstract class FluidSourceMixin {
    @Shadow protected abstract boolean canConvertToSource(Level world);

    @ModifyExpressionValue(method = "getNewLiquid", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/material/FluidState;isSource()Z"))
    private boolean count(boolean source, Level world, @Local(index = 8) BlockPos neighbor, @Local(index = 9) BlockState state) {
        return source && CooEventBus.call(new CreateFluidSourceEvent(world, neighbor, state, canConvertToSource(world))).getCanConvert();
    }

    // 原版的全局转换判定已经移至每个邻居，保留原有数量和支撑检查。
    @WrapOperation(method = "getNewLiquid", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/material/FlowingFluid;canConvertToSource(Lnet/minecraft/world/level/Level;)Z"))
    private boolean counted(FlowingFluid fluid, Level world, Operation<Boolean> original) {
        return true;
    }
}
