package cn.coostack.cooparticlesapi.mixin.events.client;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.client.*;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** 仅包围原版交给界面的回调，不在窗口级重复派发。 */
@Mixin(MouseHandler.class)
public class ScreenMouseHandlerMixin {
    /** 保留界面 mouseClicked 的消费规则与后置通知条件。 */
    @WrapOperation(method = {"method_1611"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;mouseClicked(DDI)Z"), require = 1)
    private static boolean cooparticlesapi$mouseClicked(Screen screen, double mouseX, double mouseY, int button, Operation<Boolean> original) {
        if (CooEventBus.call(new ClientScreenMouseButtonPressedPreEvent(screen, mouseX, mouseY, button)).isCancelled()) return true;
        boolean handled = original.call(screen, mouseX, mouseY, button);
        var post = CooEventBus.call(new ClientScreenMouseButtonPressedPostEvent(screen, mouseX, mouseY, button, handled, null));
        return post.getResult() == null ? handled : post.getResult();
    }

    /** 保留界面 mouseReleased 的消费规则与后置通知条件。 */
    @WrapOperation(method = {"method_1605"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;mouseReleased(DDI)Z"), require = 1)
    private static boolean cooparticlesapi$mouseReleased(Screen screen, double mouseX, double mouseY, int button, Operation<Boolean> original) {
        if (CooEventBus.call(new ClientScreenMouseButtonReleasedPreEvent(screen, mouseX, mouseY, button)).isCancelled()) return true;
        boolean handled = original.call(screen, mouseX, mouseY, button);
        var post = CooEventBus.call(new ClientScreenMouseButtonReleasedPostEvent(screen, mouseX, mouseY, button, handled, null));
        return post.getResult() == null ? handled : post.getResult();
    }

    /** 保留界面 mouseDragged 的消费规则与后置通知条件。 */
    @WrapOperation(method = {"method_55795"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;mouseDragged(DDIDD)Z"), require = 1)
    private boolean cooparticlesapi$mouseDragged(Screen screen, double mouseX, double mouseY, int mouseButton, double dragX, double dragY, Operation<Boolean> original) {
        if (CooEventBus.call(new ClientScreenMouseDraggedPreEvent(screen, mouseX, mouseY, mouseButton, dragX, dragY)).isCancelled()) return true;
        boolean handled = original.call(screen, mouseX, mouseY, mouseButton, dragX, dragY);
        if (!handled) CooEventBus.call(new ClientScreenMouseDraggedPostEvent(screen, mouseX, mouseY, mouseButton, dragX, dragY));
        return handled;
    }

    /** 保留界面 mouseScrolled 的消费规则与后置通知条件。 */
    @WrapOperation(method = {"onScroll"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;mouseScrolled(DDDD)Z"), require = 1)
    private boolean cooparticlesapi$mouseScrolled(Screen screen, double mouseX, double mouseY, double scrollDeltaX, double scrollDeltaY, Operation<Boolean> original) {
        if (CooEventBus.call(new ClientScreenMouseScrolledPreEvent(screen, mouseX, mouseY, scrollDeltaX, scrollDeltaY)).isCancelled()) return true;
        boolean handled = original.call(screen, mouseX, mouseY, scrollDeltaX, scrollDeltaY);
        if (!handled) CooEventBus.call(new ClientScreenMouseScrolledPostEvent(screen, mouseX, mouseY, scrollDeltaX, scrollDeltaY));
        return handled;
    }
}
