package cn.coostack.cooparticlesapi.mixin.events.world;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.block.PortalSpawnEvent;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.portal.PortalShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import java.util.Optional;

@Mixin(BaseFireBlock.class)
abstract class PortalSpawnMixin {
    @ModifyExpressionValue(method = "onPlace", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/portal/PortalShape;findEmptyPortalShape(Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction$Axis;)Ljava/util/Optional;"))
    private Optional<PortalShape> check(Optional<PortalShape> shape, BlockState state, Level world, BlockPos pos) {
        if (shape.isPresent() && CooEventBus.call(new PortalSpawnEvent(world, pos, state, shape.get())).isCancelled()) {
            return Optional.empty();
        }
        return shape;
    }
}
