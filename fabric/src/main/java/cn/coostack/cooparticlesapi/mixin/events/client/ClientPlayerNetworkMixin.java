package cn.coostack.cooparticlesapi.mixin.events.client;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.client.ClientPlayerNetworkEvent;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 在本地玩家重置位置后、加入客户端世界之前派发。 */
@Mixin(ClientPacketListener.class)
public class ClientPlayerNetworkMixin {
    @Inject(method = "handleLogin", at = @At(value = "INVOKE", shift = At.Shift.AFTER,
            target = "Lnet/minecraft/client/player/LocalPlayer;resetPos()V"))
    private void cooparticlesapi$login(CallbackInfo ci) {
        var client = Minecraft.getInstance();
        var player = client.player;
        CooEventBus.call(new ClientPlayerNetworkEvent.LoggingIn(client.gameMode, player, player.connection.getConnection()));
    }

    @Inject(method = "handleRespawn", at = @At(value = "INVOKE", shift = At.Shift.AFTER,
            target = "Lnet/minecraft/client/player/LocalPlayer;resetPos()V"))
    private void cooparticlesapi$respawn(CallbackInfo ci, @Local(ordinal = 0) LocalPlayer oldPlayer) {
        var client = Minecraft.getInstance();
        var player = client.player;
        CooEventBus.call(new ClientPlayerNetworkEvent.Clone(client.gameMode, oldPlayer, player, player.connection.getConnection()));
    }
}
