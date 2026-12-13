package cn.coostack.cooparticlesapi.mixin.events.client;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.client.*;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** 仅包围原版交给界面的回调，不在窗口级重复派发。 */
@Mixin(KeyboardHandler.class)
public class ScreenKeyboardHandlerMixin {
    /** 保留界面 keyPressed 的消费规则与后置通知条件。 */
    @WrapOperation(method = {"method_1454"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;keyPressed(III)Z"), require = 1)
    private static boolean cooparticlesapi$keyPressed(Screen screen, int keyCode, int scanCode, int modifiers, Operation<Boolean> original) {
        if (CooEventBus.call(new ClientScreenKeyPressedPreEvent(screen, keyCode, scanCode, modifiers)).isCancelled()) return true;
        boolean handled = original.call(screen, keyCode, scanCode, modifiers);
        return handled || CooEventBus.call(new ClientScreenKeyPressedPostEvent(screen, keyCode, scanCode, modifiers)).isCancelled();
    }

    /** 保留界面 keyReleased 的消费规则与后置通知条件。 */
    @WrapOperation(method = {"method_1454"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;keyReleased(III)Z"), require = 1)
    private static boolean cooparticlesapi$keyReleased(Screen screen, int keyCode, int scanCode, int modifiers, Operation<Boolean> original) {
        if (CooEventBus.call(new ClientScreenKeyReleasedPreEvent(screen, keyCode, scanCode, modifiers)).isCancelled()) return true;
        boolean handled = original.call(screen, keyCode, scanCode, modifiers);
        return handled || CooEventBus.call(new ClientScreenKeyReleasedPostEvent(screen, keyCode, scanCode, modifiers)).isCancelled();
    }

    /** 保留界面 charTyped 的消费规则与后置通知条件。 */
    @WrapOperation(method = {"method_1473", "method_1458"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/events/GuiEventListener;charTyped(CI)Z"), require = 2)
    private static boolean cooparticlesapi$charTyped(GuiEventListener target, char codePoint, int modifiers, Operation<Boolean> original) {
        Screen screen = (Screen) target;
        if (CooEventBus.call(new ClientScreenCharacterTypedPreEvent(screen, codePoint, modifiers)).isCancelled()) return true;
        boolean handled = original.call(screen, codePoint, modifiers);
        if (!handled) CooEventBus.call(new ClientScreenCharacterTypedPostEvent(screen, codePoint, modifiers));
        return handled;
    }
}
