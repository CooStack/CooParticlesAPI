package cn.coostack.cooparticlesapi.mixin.events.server;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.server.GameShuttingDownEvent;
import net.minecraft.server.dedicated.DedicatedServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DedicatedServer.class)
abstract class DedicatedShutdownMixin {
    @Inject(method = "stopServer", at = @At("HEAD"))
    private void coo$shutdown(CallbackInfo info) {
        CooEventBus.call(new GameShuttingDownEvent());
    }
}
