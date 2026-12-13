package cn.coostack.cooparticlesapi.mixin.events.client;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.client.ClientCharInputPostEvent;
import cn.coostack.cooparticlesapi.event.events.client.ClientCharInputPreEvent;
import cn.coostack.cooparticlesapi.event.events.client.ClientKeyInputPostEvent;
import cn.coostack.cooparticlesapi.event.events.client.ClientKeyInputPreEvent;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 将 KeyboardHandler 的客户端回调同步派发到公共事件总线。 */
@Mixin(KeyboardHandler.class)
public abstract class KeyboardHandlerEventsMixin {
    /** 原始按键处理前。 */
    @Inject(method = "keyPress(JIIII)V", at = @At("HEAD"))
    private void cooparticlesapi$ClientKeyInputPreEvent(long window, int key, int scanCode, int action, int mods, CallbackInfo ci) {
        if (window != Minecraft.getInstance().getWindow().getWindow()) {
            return;
        }
        CooEventBus.call(new ClientKeyInputPreEvent(Minecraft.getInstance(), window, key, scanCode, action, mods));
    }

    /** 原始按键处理正常返回后。 */
    @Inject(method = "keyPress(JIIII)V", at = @At("RETURN"))
    private void cooparticlesapi$ClientKeyInputPostEvent(long window, int key, int scanCode, int action, int mods, CallbackInfo ci) {
        if (window != Minecraft.getInstance().getWindow().getWindow()) {
            return;
        }
        CooEventBus.call(new ClientKeyInputPostEvent(Minecraft.getInstance(), window, key, scanCode, action, mods));
    }

    /** 字符输入处理前。取消将跳过本次原版处理。 */
    @Inject(method = "charTyped(JII)V", at = @At("HEAD"), cancellable = true)
    private void cooparticlesapi$ClientCharInputPreEvent(long window, int codePoint, int mods, CallbackInfo ci) {
        if (window != Minecraft.getInstance().getWindow().getWindow()) {
            return;
        }
        if (CooEventBus.call(new ClientCharInputPreEvent(Minecraft.getInstance(), window, codePoint, mods)).isCancelled()) {
            ci.cancel();
        }
    }

    /** 字符输入处理正常返回后。 */
    @Inject(method = "charTyped(JII)V", at = @At("RETURN"))
    private void cooparticlesapi$ClientCharInputPostEvent(long window, int codePoint, int mods, CallbackInfo ci) {
        if (window != Minecraft.getInstance().getWindow().getWindow()) {
            return;
        }
        CooEventBus.call(new ClientCharInputPostEvent(Minecraft.getInstance(), window, codePoint, mods));
    }
}
