package cn.coostack.cooparticlesapi.mixin.events.client;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.client.ClientDisplayResizePostEvent;
import cn.coostack.cooparticlesapi.event.events.client.ClientDisplayResizePreEvent;
import cn.coostack.cooparticlesapi.event.events.client.ClientScreenChangePostEvent;
import cn.coostack.cooparticlesapi.event.events.client.ClientScreenChangePreEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 将 Minecraft 的客户端回调同步派发到公共事件总线。 */
@Mixin(Minecraft.class)
public abstract class MinecraftEventsMixin {
    /** 界面切换请求处理前。 */
    @Inject(method = "setScreen(Lnet/minecraft/client/gui/screens/Screen;)V", at = @At("HEAD"))
    private void cooparticlesapi$ClientScreenChangePreEvent(Screen requested, CallbackInfo ci) {
        CooEventBus.call(new ClientScreenChangePreEvent(Minecraft.getInstance(), Minecraft.getInstance().screen, requested));
    }

    /** 界面切换请求处理正常返回后。 */
    @Inject(method = "setScreen(Lnet/minecraft/client/gui/screens/Screen;)V", at = @At("RETURN"))
    private void cooparticlesapi$ClientScreenChangePostEvent(Screen requested, CallbackInfo ci) {
        CooEventBus.call(new ClientScreenChangePostEvent(Minecraft.getInstance(), Minecraft.getInstance().screen, requested));
    }

    /** 窗口尺寸更新前。 */
    @Inject(method = "resizeDisplay()V", at = @At("HEAD"))
    private void cooparticlesapi$ClientDisplayResizePreEvent(CallbackInfo ci) {
        CooEventBus.call(new ClientDisplayResizePreEvent(Minecraft.getInstance()));
    }

    /** 窗口尺寸更新正常返回后。 */
    @Inject(method = "resizeDisplay()V", at = @At("RETURN"))
    private void cooparticlesapi$ClientDisplayResizePostEvent(CallbackInfo ci) {
        CooEventBus.call(new ClientDisplayResizePostEvent(Minecraft.getInstance()));
    }
}
