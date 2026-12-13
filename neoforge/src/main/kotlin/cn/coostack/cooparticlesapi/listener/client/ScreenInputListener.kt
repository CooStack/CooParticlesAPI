package cn.coostack.cooparticlesapi.listener.client

import cn.coostack.cooparticlesapi.CooParticlesConstants
import cn.coostack.cooparticlesapi.event.CooEventBus
import cn.coostack.cooparticlesapi.event.events.client.*
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.ScreenEvent

/** 直接订阅原生屏幕输入，保留前序监听器对鼠标处理结果的修改。 */
@EventBusSubscriber(modid = CooParticlesConstants.MOD_ID, value = [Dist.CLIENT])
object ScreenInputListener {
    /** 转发原生 [ScreenEvent.KeyPressed.Pre]，参数 e 为本次界面输入。 */
    @JvmStatic
    @SubscribeEvent
    fun onKeyPressedPre(e: ScreenEvent.KeyPressed.Pre) {
        if (CooEventBus.call(ClientScreenKeyPressedPreEvent(e.screen, e.keyCode, e.scanCode, e.modifiers)).isCancelled) e.isCanceled = true
    }

    /** 转发原生 [ScreenEvent.KeyPressed.Post]，参数 e 为本次界面输入。 */
    @JvmStatic
    @SubscribeEvent
    fun onKeyPressedPost(e: ScreenEvent.KeyPressed.Post) {
        if (CooEventBus.call(ClientScreenKeyPressedPostEvent(e.screen, e.keyCode, e.scanCode, e.modifiers)).isCancelled) e.isCanceled = true
    }

    /** 转发原生 [ScreenEvent.KeyReleased.Pre]，参数 e 为本次界面输入。 */
    @JvmStatic
    @SubscribeEvent
    fun onKeyReleasedPre(e: ScreenEvent.KeyReleased.Pre) {
        if (CooEventBus.call(ClientScreenKeyReleasedPreEvent(e.screen, e.keyCode, e.scanCode, e.modifiers)).isCancelled) e.isCanceled = true
    }

    /** 转发原生 [ScreenEvent.KeyReleased.Post]，参数 e 为本次界面输入。 */
    @JvmStatic
    @SubscribeEvent
    fun onKeyReleasedPost(e: ScreenEvent.KeyReleased.Post) {
        if (CooEventBus.call(ClientScreenKeyReleasedPostEvent(e.screen, e.keyCode, e.scanCode, e.modifiers)).isCancelled) e.isCanceled = true
    }

    /** 转发原生 [ScreenEvent.CharacterTyped.Pre]，参数 e 为本次界面输入。 */
    @JvmStatic
    @SubscribeEvent
    fun onCharacterTypedPre(e: ScreenEvent.CharacterTyped.Pre) {
        if (CooEventBus.call(ClientScreenCharacterTypedPreEvent(e.screen, e.codePoint, e.modifiers)).isCancelled) e.isCanceled = true
    }

    /** 转发原生 [ScreenEvent.CharacterTyped.Post]，参数 e 为本次界面输入。 */
    @JvmStatic
    @SubscribeEvent
    fun onCharacterTypedPost(e: ScreenEvent.CharacterTyped.Post) {
        CooEventBus.call(ClientScreenCharacterTypedPostEvent(e.screen, e.codePoint, e.modifiers))
    }

    /** 转发原生 [ScreenEvent.MouseButtonPressed.Pre]，参数 e 为本次界面输入。 */
    @JvmStatic
    @SubscribeEvent
    fun onMouseButtonPressedPre(e: ScreenEvent.MouseButtonPressed.Pre) {
        if (CooEventBus.call(ClientScreenMouseButtonPressedPreEvent(e.screen, e.mouseX, e.mouseY, e.button)).isCancelled) e.isCanceled = true
    }

    /** 转发原生 [ScreenEvent.MouseButtonPressed.Post]，参数 e 为本次界面输入。 */
    @JvmStatic
    @SubscribeEvent
    fun onMouseButtonPressedPost(e: ScreenEvent.MouseButtonPressed.Post) {
        val event = ClientScreenMouseButtonPressedPostEvent(e.screen, e.mouseX, e.mouseY, e.button, e.wasClickHandled())
        event.result = when (e.result) {
            ScreenEvent.MouseButtonPressed.Post.Result.FORCE_HANDLED -> true
            ScreenEvent.MouseButtonPressed.Post.Result.FORCE_UNHANDLED -> false
            else -> null
        }
        e.result = when (CooEventBus.call(event).result) {
            true -> ScreenEvent.MouseButtonPressed.Post.Result.FORCE_HANDLED
            false -> ScreenEvent.MouseButtonPressed.Post.Result.FORCE_UNHANDLED
            null -> ScreenEvent.MouseButtonPressed.Post.Result.DEFAULT
        }
    }

    /** 转发原生 [ScreenEvent.MouseButtonReleased.Pre]，参数 e 为本次界面输入。 */
    @JvmStatic
    @SubscribeEvent
    fun onMouseButtonReleasedPre(e: ScreenEvent.MouseButtonReleased.Pre) {
        if (CooEventBus.call(ClientScreenMouseButtonReleasedPreEvent(e.screen, e.mouseX, e.mouseY, e.button)).isCancelled) e.isCanceled = true
    }

    /** 转发原生 [ScreenEvent.MouseButtonReleased.Post]，参数 e 为本次界面输入。 */
    @JvmStatic
    @SubscribeEvent
    fun onMouseButtonReleasedPost(e: ScreenEvent.MouseButtonReleased.Post) {
        val event = ClientScreenMouseButtonReleasedPostEvent(e.screen, e.mouseX, e.mouseY, e.button, e.wasReleaseHandled())
        event.result = when (e.result) {
            ScreenEvent.MouseButtonReleased.Post.Result.FORCE_HANDLED -> true
            ScreenEvent.MouseButtonReleased.Post.Result.FORCE_UNHANDLED -> false
            else -> null
        }
        e.result = when (CooEventBus.call(event).result) {
            true -> ScreenEvent.MouseButtonReleased.Post.Result.FORCE_HANDLED
            false -> ScreenEvent.MouseButtonReleased.Post.Result.FORCE_UNHANDLED
            null -> ScreenEvent.MouseButtonReleased.Post.Result.DEFAULT
        }
    }

    /** 转发原生 [ScreenEvent.MouseDragged.Pre]，参数 e 为本次界面输入。 */
    @JvmStatic
    @SubscribeEvent
    fun onMouseDraggedPre(e: ScreenEvent.MouseDragged.Pre) {
        if (CooEventBus.call(ClientScreenMouseDraggedPreEvent(e.screen, e.mouseX, e.mouseY, e.mouseButton, e.dragX, e.dragY)).isCancelled) e.isCanceled = true
    }

    /** 转发原生 [ScreenEvent.MouseDragged.Post]，参数 e 为本次界面输入。 */
    @JvmStatic
    @SubscribeEvent
    fun onMouseDraggedPost(e: ScreenEvent.MouseDragged.Post) {
        CooEventBus.call(ClientScreenMouseDraggedPostEvent(e.screen, e.mouseX, e.mouseY, e.mouseButton, e.dragX, e.dragY))
    }

    /** 转发原生 [ScreenEvent.MouseScrolled.Pre]，参数 e 为本次界面输入。 */
    @JvmStatic
    @SubscribeEvent
    fun onMouseScrolledPre(e: ScreenEvent.MouseScrolled.Pre) {
        if (CooEventBus.call(ClientScreenMouseScrolledPreEvent(e.screen, e.mouseX, e.mouseY, e.scrollDeltaX, e.scrollDeltaY)).isCancelled) e.isCanceled = true
    }

    /** 转发原生 [ScreenEvent.MouseScrolled.Post]，参数 e 为本次界面输入。 */
    @JvmStatic
    @SubscribeEvent
    fun onMouseScrolledPost(e: ScreenEvent.MouseScrolled.Post) {
        CooEventBus.call(ClientScreenMouseScrolledPostEvent(e.screen, e.mouseX, e.mouseY, e.scrollDeltaX, e.scrollDeltaY))
    }
}
