package cn.coostack.cooparticlesapi.mixin.events.client;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.client.ClientCrosshairRenderPostEvent;
import cn.coostack.cooparticlesapi.event.events.client.ClientCrosshairRenderPreEvent;
import cn.coostack.cooparticlesapi.event.events.client.ClientGuiRenderPostEvent;
import cn.coostack.cooparticlesapi.event.events.client.ClientGuiRenderPreEvent;
import cn.coostack.cooparticlesapi.event.events.client.ClientOverlayMessageEvent;
import cn.coostack.cooparticlesapi.event.events.client.ClientSubtitleEvent;
import cn.coostack.cooparticlesapi.event.events.client.ClientTitleEvent;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 将 Gui 的客户端回调同步派发到公共事件总线。 */
@Mixin(Gui.class)
public abstract class GuiEventsMixin {
    /** 游戏叠加界面绘制前。取消将跳过本次原版处理。 */
    @Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/DeltaTracker;)V", at = @At("HEAD"), cancellable = true)
    private void cooparticlesapi$ClientGuiRenderPreEvent(GuiGraphics graphics, DeltaTracker delta, CallbackInfo ci) {
        if (CooEventBus.call(new ClientGuiRenderPreEvent(Minecraft.getInstance(), graphics, delta)).isCancelled()) {
            ci.cancel();
        }
    }

    /** 游戏叠加界面绘制正常返回后。 */
    @Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/DeltaTracker;)V", at = @At("RETURN"))
    private void cooparticlesapi$ClientGuiRenderPostEvent(GuiGraphics graphics, DeltaTracker delta, CallbackInfo ci) {
        CooEventBus.call(new ClientGuiRenderPostEvent(Minecraft.getInstance(), graphics, delta));
    }

    /** 准星绘制前。取消将跳过本次原版处理。 */
    @Inject(method = "renderCrosshair(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/DeltaTracker;)V", at = @At("HEAD"), cancellable = true)
    private void cooparticlesapi$ClientCrosshairRenderPreEvent(GuiGraphics graphics, DeltaTracker delta, CallbackInfo ci) {
        if (CooEventBus.call(new ClientCrosshairRenderPreEvent(Minecraft.getInstance(), graphics, delta)).isCancelled()) {
            ci.cancel();
        }
    }

    /** 准星绘制正常返回后。 */
    @Inject(method = "renderCrosshair(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/DeltaTracker;)V", at = @At("RETURN"))
    private void cooparticlesapi$ClientCrosshairRenderPostEvent(GuiGraphics graphics, DeltaTracker delta, CallbackInfo ci) {
        CooEventBus.call(new ClientCrosshairRenderPostEvent(Minecraft.getInstance(), graphics, delta));
    }

    /** 设置主标题前。取消将跳过本次原版处理。 */
    @Inject(method = "setTitle(Lnet/minecraft/network/chat/Component;)V", at = @At("HEAD"), cancellable = true)
    private void cooparticlesapi$ClientTitleEvent(Component title, CallbackInfo ci) {
        if (CooEventBus.call(new ClientTitleEvent(Minecraft.getInstance(), title)).isCancelled()) {
            ci.cancel();
        }
    }

    /** 设置副标题前。取消将跳过本次原版处理。 */
    @Inject(method = "setSubtitle(Lnet/minecraft/network/chat/Component;)V", at = @At("HEAD"), cancellable = true)
    private void cooparticlesapi$ClientSubtitleEvent(Component subtitle, CallbackInfo ci) {
        if (CooEventBus.call(new ClientSubtitleEvent(Minecraft.getInstance(), subtitle)).isCancelled()) {
            ci.cancel();
        }
    }

    /** 设置动作栏消息前。取消将跳过本次原版处理。 */
    @Inject(method = "setOverlayMessage(Lnet/minecraft/network/chat/Component;Z)V", at = @At("HEAD"), cancellable = true)
    private void cooparticlesapi$ClientOverlayMessageEvent(Component message, boolean animate, CallbackInfo ci) {
        if (CooEventBus.call(new ClientOverlayMessageEvent(Minecraft.getInstance(), message, animate)).isCancelled()) {
            ci.cancel();
        }
    }
}
