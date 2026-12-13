package cn.coostack.cooparticlesapi.mixin.events.client;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.client.ClientPlayerNetworkEvent;
import net.minecraft.client.Minecraft;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 只监听实际执行拆除的重载，避免外层转发重复派发。 */
@Mixin(Minecraft.class)
public class ClientPlayerLogoutMixin {
    @Inject(method = "disconnect(Lnet/minecraft/client/gui/screens/Screen;Z)V", at = @At(value = "FIELD",
            target = "Lnet/minecraft/client/Minecraft;gameMode:Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;",
            opcode = Opcodes.PUTFIELD))
    private void cooparticlesapi$logout(CallbackInfo ci) {
        var client = Minecraft.getInstance();
        var player = client.player;
        var connection = player == null || player.connection == null ? null : player.connection.getConnection();
        CooEventBus.call(new ClientPlayerNetworkEvent.LoggingOut(client.gameMode, player, connection));
    }
}
