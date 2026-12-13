package cn.coostack.cooparticlesapi.mixin.events.world;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.block.BlockGrowFeatureEvent;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Cancellable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.Optional;

@Mixin(TreeGrower.class)
abstract class TreeFeatureMixin {
    @ModifyExpressionValue(method = "growTree", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/Registry;getHolder(Lnet/minecraft/resources/ResourceKey;)Ljava/util/Optional;"), require = 2)
    private Optional<Holder<ConfiguredFeature<?, ?>>> choose(Optional<Holder<ConfiguredFeature<?, ?>>> feature,
            ServerLevel world, ChunkGenerator generator, BlockPos pos, BlockState state, RandomSource random,
            @Cancellable CallbackInfoReturnable<Boolean> callback) {
        var event = CooEventBus.call(new BlockGrowFeatureEvent(world, random, pos, feature.orElse(null)));
        if (event.isCancelled()) callback.setReturnValue(false);
        return Optional.ofNullable(event.getFeature());
    }
}
