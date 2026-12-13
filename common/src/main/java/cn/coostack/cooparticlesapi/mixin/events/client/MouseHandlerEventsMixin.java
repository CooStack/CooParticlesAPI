package cn.coostack.cooparticlesapi.mixin.events.client;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.client.ClientMouseButtonPostEvent;
import cn.coostack.cooparticlesapi.event.events.client.ClientMouseButtonPreEvent;
import cn.coostack.cooparticlesapi.event.events.client.ClientMouseMovePostEvent;
import cn.coostack.cooparticlesapi.event.events.client.ClientMouseMovePreEvent;
import cn.coostack.cooparticlesapi.event.events.client.ClientMouseScrollPostEvent;
import cn.coostack.cooparticlesapi.event.events.client.ClientMouseScrollPreEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 将 MouseHandler 的客户端回调同步派发到公共事件总线。 */
@Mixin(MouseHandler.class)
public abstract class MouseHandlerEventsMixin {
    /** 鼠标按键处理前。 */
    @Inject(method = "onPress(JIII)V", at = @At("HEAD"))
    private void cooparticlesapi$ClientMouseButtonPreEvent(long window, int button, int action, int mods, CallbackInfo ci) {
        if (window != Minecraft.getInstance().getWindow().getWindow()) {
            return;
        }
        CooEventBus.call(new ClientMouseButtonPreEvent(Minecraft.getInstance(), window, button, action, mods));
    }

    /** 鼠标按键处理正常返回后。 */
    @Inject(method = "onPress(JIII)V", at = @At("RETURN"))
    private void cooparticlesapi$ClientMouseButtonPostEvent(long window, int button, int action, int mods, CallbackInfo ci) {
        if (window != Minecraft.getInstance().getWindow().getWindow()) {
            return;
        }
        CooEventBus.call(new ClientMouseButtonPostEvent(Minecraft.getInstance(), window, button, action, mods));
    }

    /** 滚轮输入处理前。取消将跳过本次原版处理。 */
    @Inject(method = "onScroll(JDD)V", at = @At("HEAD"), cancellable = true)
    private void cooparticlesapi$ClientMouseScrollPreEvent(long window, double horizontal, double vertical, CallbackInfo ci) {
        if (window != Minecraft.getInstance().getWindow().getWindow()) {
            return;
        }
        if (CooEventBus.call(new ClientMouseScrollPreEvent(Minecraft.getInstance(), window, horizontal, vertical)).isCancelled()) {
            ci.cancel();
        }
    }

    /** 滚轮输入处理正常返回后。 */
    @Inject(method = "onScroll(JDD)V", at = @At("RETURN"))
    private void cooparticlesapi$ClientMouseScrollPostEvent(long window, double horizontal, double vertical, CallbackInfo ci) {
        if (window != Minecraft.getInstance().getWindow().getWindow()) {
            return;
        }
        CooEventBus.call(new ClientMouseScrollPostEvent(Minecraft.getInstance(), window, horizontal, vertical));
    }

    /** 鼠标移动处理前。 */
    @Inject(method = "onMove(JDD)V", at = @At("HEAD"))
    private void cooparticlesapi$ClientMouseMovePreEvent(long window, double x, double y, CallbackInfo ci) {
        if (window != Minecraft.getInstance().getWindow().getWindow()) {
            return;
        }
        CooEventBus.call(new ClientMouseMovePreEvent(Minecraft.getInstance(), window, x, y));
    }

    /** 鼠标移动处理正常返回后。 */
    @Inject(method = "onMove(JDD)V", at = @At("RETURN"))
    private void cooparticlesapi$ClientMouseMovePostEvent(long window, double x, double y, CallbackInfo ci) {
        if (window != Minecraft.getInstance().getWindow().getWindow()) {
            return;
        }
        CooEventBus.call(new ClientMouseMovePostEvent(Minecraft.getInstance(), window, x, y));
    }
}
