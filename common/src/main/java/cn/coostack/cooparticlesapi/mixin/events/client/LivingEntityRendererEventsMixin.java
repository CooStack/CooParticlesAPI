package cn.coostack.cooparticlesapi.mixin.events.client;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.client.ClientLivingRenderPostEvent;
import cn.coostack.cooparticlesapi.event.events.client.ClientLivingRenderPreEvent;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 将 LivingEntityRenderer 的客户端回调同步派发到公共事件总线。 */
@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererEventsMixin {
    /** 生物基础渲染器绘制前。取消将跳过本次原版处理。 */
    @Inject(method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At("HEAD"), cancellable = true)
    private void cooparticlesapi$ClientLivingRenderPreEvent(LivingEntity entity, float yaw, float partialTick, PoseStack poses, MultiBufferSource buffers, int light, CallbackInfo ci) {
        if (CooEventBus.call(new ClientLivingRenderPreEvent(Minecraft.getInstance(), entity, yaw, partialTick, poses, buffers, light)).isCancelled()) {
            ci.cancel();
        }
    }

    /** 生物基础渲染器绘制正常返回后。 */
    @Inject(method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At("RETURN"))
    private void cooparticlesapi$ClientLivingRenderPostEvent(LivingEntity entity, float yaw, float partialTick, PoseStack poses, MultiBufferSource buffers, int light, CallbackInfo ci) {
        CooEventBus.call(new ClientLivingRenderPostEvent(Minecraft.getInstance(), entity, yaw, partialTick, poses, buffers, light));
    }
}
