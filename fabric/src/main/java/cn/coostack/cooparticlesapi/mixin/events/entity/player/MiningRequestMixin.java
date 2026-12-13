package cn.coostack.cooparticlesapi.mixin.events.entity.player;

import cn.coostack.cooparticlesapi.listener.FabricPlayerEvents;
import cn.coostack.cooparticlesapi.event.events.entity.player.PlayerAttackBlockEvent;
import com.llamalad7.mixinextras.injector.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 在服务端执行停止或中止逻辑前检查请求。 */
@Mixin(ServerPlayerGameMode.class)
abstract class MiningRequestMixin {
    @Shadow @Final protected ServerPlayer player;

    @Inject(method = "handleBlockBreakAction", at = @At("HEAD"), cancellable = true)
    private void onMiningRequest(BlockPos pos, ServerboundPlayerActionPacket.Action action, Direction face,
                                 int height, int sequence, CallbackInfo ci, @Share("attack") LocalRef<PlayerAttackBlockEvent> ref) {
        if (action == ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK) {
            var event = FabricPlayerEvents.attack(player, pos, face);
            ref.set(event);
            if (event.isCancelled()) ci.cancel();
        } else if (FabricPlayerEvents.cancelMining(player, pos, face, action)) ci.cancel();
    }

    @WrapWithCondition(method = "handleBlockBreakAction", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/state/BlockState;attack(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/player/Player;)V"))
    private boolean allowAttack(BlockState state, Level level, BlockPos pos, Player actor,
                                @Share("attack") LocalRef<PlayerAttackBlockEvent> ref) {
        return FabricPlayerEvents.permitted(ref.get(), true);
    }
}
