package cn.coostack.cooparticlesapi.mixin.events.entity.player;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.entity.player.*;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 仅在服务端玩家的实际操作路径发布，不将初始化背包视为打开菜单。 */
@Mixin(ServerPlayer.class)
abstract class PlayerServerActionsMixin {
    @Inject(method = "initMenu", at = @At("TAIL"))
    private void menuOpened(AbstractContainerMenu menu, CallbackInfo ci) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        if (menu != player.inventoryMenu) CooEventBus.call(new PlayerContainerOpenEvent(player, menu));
    }

    @Inject(method = "doCloseContainer", at = @At("HEAD"))
    private void menuClosed(CallbackInfo ci) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        CooEventBus.call(new PlayerContainerCloseEvent(player, player.containerMenu));
    }

    @Inject(method = "setRespawnPosition", at = @At("HEAD"), cancellable = true)
    private void spawn(ResourceKey<Level> dimension, BlockPos pos, float angle, boolean forced, boolean notify, CallbackInfo ci) {
        var event = new PlayerSetSpawnEvent((ServerPlayer) (Object) this, dimension, pos, forced);
        if (CooEventBus.call(event).isCancelled()) ci.cancel();
    }

    @Inject(method = "setGameMode", at = @At("HEAD"), cancellable = true)
    private void changeMode(CallbackInfoReturnable<Boolean> cir, @Local(argsOnly = true) LocalRef<GameType> mode) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        var event = new PlayerChangeGameModeEvent(player, player.gameMode.getGameModeForPlayer(), mode.get());
        if (CooEventBus.call(event).isCancelled()) cir.setReturnValue(false);
        else mode.set(event.getNewGameMode());
    }

    @Inject(method = "updateOptions", at = @At("HEAD"))
    private void clientInformationChanged(ClientInformation options, CallbackInfo ci) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        if (player.connection != null) {
            CooEventBus.call(new PlayerClientInformationUpdatedEvent(player, player.clientInformation(), options));
        }
    }
}
