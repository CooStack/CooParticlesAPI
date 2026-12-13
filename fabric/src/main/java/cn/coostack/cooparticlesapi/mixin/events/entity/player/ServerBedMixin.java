package cn.coostack.cooparticlesapi.mixin.events.entity.player;

import cn.coostack.cooparticlesapi.listener.SleepDecisions;
import com.mojang.datafixers.util.Either;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Player.BedSleepingProblem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 成功分支在真正入睡前允许拒绝，失败分支只替换错误原因，不伪造成功结果。 */
@Mixin(ServerPlayer.class)
abstract class ServerBedMixin {
    @Inject(method = "startSleepInBed", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;startSleepInBed(Lnet/minecraft/core/BlockPos;)Lcom/mojang/datafixers/util/Either;"), cancellable = true)
    private void allowed(BlockPos pos, CallbackInfoReturnable<Either<BedSleepingProblem, Unit>> cir,
                         @Share("checked") LocalBooleanRef checked) {
        checked.set(true);
        var problem = SleepDecisions.start((ServerPlayer) (Object) this, pos, null, null);
        if (problem != null) cir.setReturnValue(Either.left(problem));
    }

    @Inject(method = "startSleepInBed", at = @At("RETURN"), cancellable = true)
    private void denied(BlockPos pos, CallbackInfoReturnable<Either<BedSleepingProblem, Unit>> cir,
                        @Share("checked") LocalBooleanRef checked) {
        if (checked.get()) return;
        var original = cir.getReturnValue().left().orElse(null);
        if (original == null) return;
        var problem = SleepDecisions.start((ServerPlayer) (Object) this, pos, original, original);
        if (problem != null && problem != original) cir.setReturnValue(Either.left(problem));
    }
}
