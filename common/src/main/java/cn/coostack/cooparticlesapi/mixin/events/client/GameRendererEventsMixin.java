package cn.coostack.cooparticlesapi.mixin.events.client;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.client.ClientComputeFovEvent;
import cn.coostack.cooparticlesapi.event.events.client.ClientFrameRenderPostEvent;
import cn.coostack.cooparticlesapi.event.events.client.ClientFrameRenderPreEvent;
import cn.coostack.cooparticlesapi.event.events.client.ClientLevelRenderPostEvent;
import cn.coostack.cooparticlesapi.event.events.client.ClientLevelRenderPreEvent;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 将 GameRenderer 的客户端回调同步派发到公共事件总线。 */
@Mixin(GameRenderer.class)
public abstract class GameRendererEventsMixin {
    /** 计算摄像机视场角后。 */
    @Inject(method = "getFov(Lnet/minecraft/client/Camera;FZ)D", at = @At("RETURN"), cancellable = true)
    private void cooparticlesapi$ClientComputeFovEvent(Camera camera, float partialTick, boolean useSetting, CallbackInfoReturnable<Double> cir) {
        cir.setReturnValue(CooEventBus.call(new ClientComputeFovEvent(Minecraft.getInstance(), camera, partialTick, useSetting, cir.getReturnValueD())).getFov());
    }

    /** 世界绘制前。 */
    @Inject(method = "renderLevel(Lnet/minecraft/client/DeltaTracker;)V", at = @At("HEAD"))
    private void cooparticlesapi$ClientLevelRenderPreEvent(DeltaTracker delta, CallbackInfo ci) {
        CooEventBus.call(new ClientLevelRenderPreEvent(Minecraft.getInstance(), delta));
    }

    /** 世界绘制正常返回后。 */
    @Inject(method = "renderLevel(Lnet/minecraft/client/DeltaTracker;)V", at = @At("RETURN"))
    private void cooparticlesapi$ClientLevelRenderPostEvent(DeltaTracker delta, CallbackInfo ci) {
        CooEventBus.call(new ClientLevelRenderPostEvent(Minecraft.getInstance(), delta));
    }

    /** 客户端帧绘制前。 */
    @Inject(method = "render(Lnet/minecraft/client/DeltaTracker;Z)V", at = @At("HEAD"))
    private void cooparticlesapi$ClientFrameRenderPreEvent(DeltaTracker delta, boolean renderLevel, CallbackInfo ci) {
        CooEventBus.call(new ClientFrameRenderPreEvent(Minecraft.getInstance(), delta, renderLevel));
    }

    /** 客户端帧绘制正常返回后。 */
    @Inject(method = "render(Lnet/minecraft/client/DeltaTracker;Z)V", at = @At("RETURN"))
    private void cooparticlesapi$ClientFrameRenderPostEvent(DeltaTracker delta, boolean renderLevel, CallbackInfo ci) {
        CooEventBus.call(new ClientFrameRenderPostEvent(Minecraft.getInstance(), delta, renderLevel));
    }
}
