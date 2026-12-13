package cn.coostack.cooparticlesapi.mixin.events.client;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.client.ClientHandRenderPostEvent;
import cn.coostack.cooparticlesapi.event.events.client.ClientHandRenderPreEvent;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 将 ItemInHandRenderer 的客户端回调同步派发到公共事件总线。 */
@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererEventsMixin {
    /** 第一人称单手绘制前。取消将跳过本次原版处理。 */
    @Inject(method = "renderArmWithItem(Lnet/minecraft/client/player/AbstractClientPlayer;FFLnet/minecraft/world/InteractionHand;FLnet/minecraft/world/item/ItemStack;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At("HEAD"), cancellable = true)
    private void cooparticlesapi$ClientHandRenderPreEvent(AbstractClientPlayer player, float partialTick, float pitch, InteractionHand hand, float swing, ItemStack stack, float equip, PoseStack poses, MultiBufferSource buffers, int light, CallbackInfo ci) {
        if (CooEventBus.call(new ClientHandRenderPreEvent(Minecraft.getInstance(), player, partialTick, pitch, hand, swing, stack, equip, poses, buffers, light)).isCancelled()) {
            ci.cancel();
        }
    }

    /** 第一人称单手绘制正常返回后。 */
    @Inject(method = "renderArmWithItem(Lnet/minecraft/client/player/AbstractClientPlayer;FFLnet/minecraft/world/InteractionHand;FLnet/minecraft/world/item/ItemStack;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At("RETURN"))
    private void cooparticlesapi$ClientHandRenderPostEvent(AbstractClientPlayer player, float partialTick, float pitch, InteractionHand hand, float swing, ItemStack stack, float equip, PoseStack poses, MultiBufferSource buffers, int light, CallbackInfo ci) {
        CooEventBus.call(new ClientHandRenderPostEvent(Minecraft.getInstance(), player, partialTick, pitch, hand, swing, stack, equip, poses, buffers, light));
    }
}
