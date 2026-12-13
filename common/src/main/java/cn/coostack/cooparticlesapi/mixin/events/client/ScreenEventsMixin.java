package cn.coostack.cooparticlesapi.mixin.events.client;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.client.ClientScreenBackgroundPostEvent;
import cn.coostack.cooparticlesapi.event.events.client.ClientScreenBackgroundPreEvent;
import cn.coostack.cooparticlesapi.event.events.client.ClientScreenInitPostEvent;
import cn.coostack.cooparticlesapi.event.events.client.ClientScreenInitPreEvent;
import cn.coostack.cooparticlesapi.event.events.client.ClientScreenRenderPostEvent;
import cn.coostack.cooparticlesapi.event.events.client.ClientScreenRenderPreEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 将 Screen 的客户端回调同步派发到公共事件总线。 */
@Mixin(Screen.class)
public abstract class ScreenEventsMixin {
    /** 界面初始化前。 */
    @Inject(method = "init(Lnet/minecraft/client/Minecraft;II)V", at = @At("HEAD"))
    private void cooparticlesapi$ClientScreenInitPreEvent(Minecraft minecraft, int width, int height, CallbackInfo ci) {
        CooEventBus.call(new ClientScreenInitPreEvent(Minecraft.getInstance(), (Screen)(Object) this, minecraft, width, height));
    }

    /** 界面初始化正常返回后。 */
    @Inject(method = "init(Lnet/minecraft/client/Minecraft;II)V", at = @At("RETURN"))
    private void cooparticlesapi$ClientScreenInitPostEvent(Minecraft minecraft, int width, int height, CallbackInfo ci) {
        CooEventBus.call(new ClientScreenInitPostEvent(Minecraft.getInstance(), (Screen)(Object) this, minecraft, width, height));
    }

    /** 界面及提示绘制前。取消将跳过本次原版处理。 */
    @Inject(method = "renderWithTooltip(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", at = @At("HEAD"), cancellable = true)
    private void cooparticlesapi$ClientScreenRenderPreEvent(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        if (CooEventBus.call(new ClientScreenRenderPreEvent(Minecraft.getInstance(), (Screen)(Object) this, graphics, mouseX, mouseY, partialTick)).isCancelled()) {
            ci.cancel();
        }
    }

    /** 界面及提示绘制正常返回后。 */
    @Inject(method = "renderWithTooltip(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", at = @At("RETURN"))
    private void cooparticlesapi$ClientScreenRenderPostEvent(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        CooEventBus.call(new ClientScreenRenderPostEvent(Minecraft.getInstance(), (Screen)(Object) this, graphics, mouseX, mouseY, partialTick));
    }

    /** 基础界面背景绘制前。取消将跳过本次原版处理。 */
    @Inject(method = "renderBackground(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", at = @At("HEAD"), cancellable = true)
    private void cooparticlesapi$ClientScreenBackgroundPreEvent(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        if (CooEventBus.call(new ClientScreenBackgroundPreEvent(Minecraft.getInstance(), (Screen)(Object) this, graphics, mouseX, mouseY, partialTick)).isCancelled()) {
            ci.cancel();
        }
    }

    /** 基础界面背景绘制正常返回后。 */
    @Inject(method = "renderBackground(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", at = @At("RETURN"))
    private void cooparticlesapi$ClientScreenBackgroundPostEvent(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        CooEventBus.call(new ClientScreenBackgroundPostEvent(Minecraft.getInstance(), (Screen)(Object) this, graphics, mouseX, mouseY, partialTick));
    }
}
