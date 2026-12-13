package cn.coostack.cooparticlesapi.mixin.events.client;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.client.ClientContainerRenderPostEvent;
import cn.coostack.cooparticlesapi.event.events.client.ClientContainerRenderPreEvent;
import cn.coostack.cooparticlesapi.event.events.client.ClientContainerTooltipPostEvent;
import cn.coostack.cooparticlesapi.event.events.client.ClientContainerTooltipPreEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 将 AbstractContainerScreen 的客户端回调同步派发到公共事件总线。 */
@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenEventsMixin {
    /** 基础容器界面绘制前。取消将跳过本次原版处理。 */
    @Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", at = @At("HEAD"), cancellable = true)
    private void cooparticlesapi$ClientContainerRenderPreEvent(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        if (CooEventBus.call(new ClientContainerRenderPreEvent(Minecraft.getInstance(), (AbstractContainerScreen)(Object) this, graphics, mouseX, mouseY, partialTick)).isCancelled()) {
            ci.cancel();
        }
    }

    /** 基础容器界面绘制正常返回后。 */
    @Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", at = @At("RETURN"))
    private void cooparticlesapi$ClientContainerRenderPostEvent(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        CooEventBus.call(new ClientContainerRenderPostEvent(Minecraft.getInstance(), (AbstractContainerScreen)(Object) this, graphics, mouseX, mouseY, partialTick));
    }

    /** 容器悬浮提示绘制前。取消将跳过本次原版处理。 */
    @Inject(method = "renderTooltip(Lnet/minecraft/client/gui/GuiGraphics;II)V", at = @At("HEAD"), cancellable = true)
    private void cooparticlesapi$ClientContainerTooltipPreEvent(GuiGraphics graphics, int mouseX, int mouseY, CallbackInfo ci) {
        if (CooEventBus.call(new ClientContainerTooltipPreEvent(Minecraft.getInstance(), (AbstractContainerScreen)(Object) this, graphics, mouseX, mouseY)).isCancelled()) {
            ci.cancel();
        }
    }

    /** 容器悬浮提示绘制正常返回后。 */
    @Inject(method = "renderTooltip(Lnet/minecraft/client/gui/GuiGraphics;II)V", at = @At("RETURN"))
    private void cooparticlesapi$ClientContainerTooltipPostEvent(GuiGraphics graphics, int mouseX, int mouseY, CallbackInfo ci) {
        CooEventBus.call(new ClientContainerTooltipPostEvent(Minecraft.getInstance(), (AbstractContainerScreen)(Object) this, graphics, mouseX, mouseY));
    }
}
