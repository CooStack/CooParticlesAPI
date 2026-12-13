package cn.coostack.cooparticlesapi.mixin.events.client;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.client.ClientViewportEvent;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FogRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 保持清屏色与后续着色器读取的雾色一致。 */
@Mixin(FogRenderer.class)
public class ViewportFogMixin {
    @Shadow private static float fogRed;
    @Shadow private static float fogGreen;
    @Shadow private static float fogBlue;

    @WrapOperation(method = "setupColor", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderSystem;clearColor(FFFF)V", ordinal = 1, remap = false))
    private static void cooparticlesapi$color(float red, float green, float blue, float alpha, Operation<Void> original,
            @Local(argsOnly = true) Camera camera, @Local(argsOnly = true, ordinal = 0) float partialTick) {
        var event = CooEventBus.call(new ClientViewportEvent.ComputeFogColor(Minecraft.getInstance(), camera, partialTick, red, green, blue));
        fogRed = event.getRed();
        fogGreen = event.getGreen();
        fogBlue = event.getBlue();
        original.call(fogRed, fogGreen, fogBlue, alpha);
    }

    @Inject(method = "setupFog", at = @At("TAIL"))
    private static void cooparticlesapi$fog(Camera camera, FogRenderer.FogMode mode, float distance, boolean thick,
            float partialTick, CallbackInfo ci) {
        var event = CooEventBus.call(new ClientViewportEvent.RenderFog(Minecraft.getInstance(), camera, partialTick,
                mode, camera.getFluidInCamera(), RenderSystem.getShaderFogStart(), RenderSystem.getShaderFogEnd(), RenderSystem.getShaderFogShape()));
        if (!event.isCancelled()) return;
        RenderSystem.setShaderFogStart(event.getNearPlaneDistance());
        RenderSystem.setShaderFogEnd(event.getFarPlaneDistance());
        RenderSystem.setShaderFogShape(event.getFogShape());
    }
}
