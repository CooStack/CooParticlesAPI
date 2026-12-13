package cn.coostack.cooparticlesapi.mixin.events.client;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.server.GameShuttingDownEvent;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
abstract class ClientShutdownMixin {
    @Inject(method = "stop", at = @At("HEAD"))
    private void coo$shutdown(CallbackInfo info) {
        if (((Minecraft) (Object) this).isRunning()) CooEventBus.call(new GameShuttingDownEvent());
    }
}
