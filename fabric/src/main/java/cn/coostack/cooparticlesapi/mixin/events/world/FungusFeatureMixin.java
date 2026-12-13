package cn.coostack.cooparticlesapi.mixin.events.world;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.block.BlockGrowFeatureEvent;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.FungusBlock;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import java.util.Optional;

@Mixin(FungusBlock.class)
abstract class FungusFeatureMixin {
    @ModifyExpressionValue(method = "performBonemeal", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/FungusBlock;getFeature(Lnet/minecraft/world/level/LevelReader;)Ljava/util/Optional;"))
    private Optional<Holder<ConfiguredFeature<?, ?>>> choose(Optional<Holder<ConfiguredFeature<?, ?>>> feature,
            ServerLevel world, RandomSource random, BlockPos pos) {
        var event = CooEventBus.call(new BlockGrowFeatureEvent(world, random, pos, feature.orElse(null)));
        return event.isCancelled() ? Optional.empty() : Optional.ofNullable(event.getFeature());
    }
}
