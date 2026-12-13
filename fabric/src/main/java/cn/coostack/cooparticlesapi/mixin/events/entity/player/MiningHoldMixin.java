package cn.coostack.cooparticlesapi.mixin.events.entity.player;

import cn.coostack.cooparticlesapi.listener.FabricPlayerEvents;
import cn.coostack.cooparticlesapi.event.events.entity.player.PlayerAttackBlockEvent;
import com.llamalad7.mixinextras.injector.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 第二次教程回调位于持续挖掘分支，跳过前面的创造模式分支。 */
@Mixin(MultiPlayerGameMode.class)
abstract class MiningHoldMixin {
    @Shadow @Final private Minecraft minecraft;

    @Inject(method = "method_41930", at = @At("HEAD"), cancellable = true)
    private void startSurvival(BlockState state, BlockPos pos, Direction face, int sequence,
                               CallbackInfoReturnable<Packet<?>> cir, @Share("attack") LocalRef<PlayerAttackBlockEvent> ref) {
        var event = FabricPlayerEvents.attack(minecraft.player, pos, face);
        ref.set(event);
        if (!FabricPlayerEvents.permitted(event, false)) {
            if (FabricPlayerEvents.permitted(event, true) && !state.isAir() && destroyProgress == 0F) {
                state.attack(minecraft.level, pos, minecraft.player);
            }
            cir.setReturnValue(new ServerboundPlayerActionPacket(ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK, pos, face, sequence));
        }
    }

    @Shadow private float destroyProgress;

    @WrapWithCondition(method = "method_41930", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/state/BlockState;attack(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/player/Player;)V"))
    private boolean allowAttack(BlockState state, Level level, BlockPos pos, Player actor,
                                @Share("attack") LocalRef<PlayerAttackBlockEvent> ref) {
        return FabricPlayerEvents.permitted(ref.get(), true);
    }

    @Inject(method = {"startDestroyBlock", "continueDestroyBlock"}, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/tutorial/Tutorial;onDestroyBlock(Lnet/minecraft/client/multiplayer/ClientLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;F)V", ordinal = 0), cancellable = true)
    private void creativeAttack(BlockPos pos, Direction face, CallbackInfoReturnable<Boolean> cir) {
        if (FabricPlayerEvents.attack(minecraft.player, pos, face).isCancelled()) cir.setReturnValue(false);
    }

    @Inject(method = "continueDestroyBlock", cancellable = true, at = @At(value = "INVOKE", ordinal = 1,
            shift = At.Shift.AFTER, target = "Lnet/minecraft/client/tutorial/Tutorial;onDestroyBlock(Lnet/minecraft/client/multiplayer/ClientLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;F)V"))
    private void onMiningHold(BlockPos pos, Direction face, CallbackInfoReturnable<Boolean> cir) {
        if (FabricPlayerEvents.cancelHold(minecraft.player, pos, face)) cir.setReturnValue(true);
    }
}
