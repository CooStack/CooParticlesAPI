package cn.coostack.cooparticlesapi.mixin.events.server;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.server.ServerStartingEvent;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 补齐世界加载完成到正式启动之间的阶段。 */
@Mixin(MinecraftServer.class)
abstract class ServerStartupMixin {
    @Inject(method = "loadLevel()V", at = @At("TAIL"))
    private void afterLevelLoaded(CallbackInfo ci) {
        CooEventBus.call(new ServerStartingEvent((MinecraftServer) (Object) this));
    }
}
