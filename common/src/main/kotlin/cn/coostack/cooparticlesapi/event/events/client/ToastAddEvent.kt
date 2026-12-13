package cn.coostack.cooparticlesapi.event.events.client

import cn.coostack.cooparticlesapi.event.api.CooEvent
import cn.coostack.cooparticlesapi.event.api.EventCancelable
import net.minecraft.client.gui.components.toasts.Toast

/**
 * 客户端通知入队前触发，取消仅阻止本次入队，不影响已有通知。
 * @property toast 准备入队的通知实例。
 */
class ToastAddEvent(val toast: Toast) : CooEvent(), EventCancelable {
    override var isCancelled = false
}
