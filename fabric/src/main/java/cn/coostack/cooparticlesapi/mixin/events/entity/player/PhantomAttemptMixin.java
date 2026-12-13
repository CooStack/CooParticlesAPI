package cn.coostack.cooparticlesapi.mixin.events.entity.player;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.entity.player.PlayerSpawnPhantomsEvent;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.PhantomSpawner;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PhantomSpawner.class)
abstract class PhantomAttemptMixin {
    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;isSpectator()Z"))
    private boolean skipPhantomAttempt(ServerPlayer player, Operation<Boolean> original, ServerLevel level,
                                       boolean hostile, boolean friendly, @Share("attempt") LocalRef<PlayerSpawnPhantomsEvent> attempt) {
        if (original.call(player)) return true;
        int difficulty = level.getCurrentDifficultyAt(player.blockPosition()).getDifficulty().getId();
        PlayerSpawnPhantomsEvent event = new PlayerSpawnPhantomsEvent(player, 1 + level.random.nextInt(difficulty + 1));
        CooEventBus.call(event);
        attempt.set(event);
        return Boolean.FALSE.equals(event.getResult());
    }

    @ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/dimension/DimensionType;hasSkyLight()Z", ordinal = 1))
    private boolean requireSky(boolean original, @Share("attempt") LocalRef<PlayerSpawnPhantomsEvent> attempt) {
        return original && !Boolean.TRUE.equals(attempt.get().getResult());
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextFloat()F"))
    private float difficultyRoll(RandomSource random, Operation<Float> original, @Share("attempt") LocalRef<PlayerSpawnPhantomsEvent> attempt) {
        return Boolean.TRUE.equals(attempt.get().getResult()) ? -1F : original.call(random);
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextInt(I)I", ordinal = 1))
    private int restRoll(RandomSource random, int bound, Operation<Integer> original, @Share("attempt") LocalRef<PlayerSpawnPhantomsEvent> attempt) {
        return Boolean.TRUE.equals(attempt.get().getResult()) ? 72000 : original.call(random, bound);
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextInt(I)I", ordinal = 5))
    private int phantomCount(RandomSource random, int bound, Operation<Integer> original, @Share("attempt") LocalRef<PlayerSpawnPhantomsEvent> attempt) {
        return Math.max(0, attempt.get().getPhantomsToSpawn()) - 1;
    }
}
