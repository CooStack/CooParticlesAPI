package cn.coostack.cooparticlesapi.mixin.events.client;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.client.ClientPlayerChangeGameTypeEvent;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.level.GameType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerInfo.class)
public class ClientPlayerGameTypeMixin {
    @Shadow private GameType gameMode;

    @Inject(method = "setGameMode", at = @At("HEAD"))
    private void coo$change(GameType next, CallbackInfo callback) {
        CooEventBus.call(new ClientPlayerChangeGameTypeEvent((PlayerInfo) (Object) this, gameMode, next));
    }
}
