package cn.coostack.cooparticlesapi.mixin.events.world;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.block.BlockGrowFeatureEvent;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.MushroomBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import java.util.Optional;

@Mixin(MushroomBlock.class)
abstract class MushroomFeatureMixin {
    @ModifyExpressionValue(method = "growMushroom", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/Registry;getHolder(Lnet/minecraft/resources/ResourceKey;)Ljava/util/Optional;"))
    private Optional<Holder<ConfiguredFeature<?, ?>>> choose(Optional<Holder<ConfiguredFeature<?, ?>>> feature,
            ServerLevel world, BlockPos pos, BlockState state, RandomSource random) {
        var event = CooEventBus.call(new BlockGrowFeatureEvent(world, random, pos, feature.orElse(null)));
        return event.isCancelled() ? Optional.empty() : Optional.ofNullable(event.getFeature());
    }
}
