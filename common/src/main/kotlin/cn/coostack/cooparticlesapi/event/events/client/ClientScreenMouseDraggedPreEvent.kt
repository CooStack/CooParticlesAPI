package cn.coostack.cooparticlesapi.event.events.client

import cn.coostack.cooparticlesapi.event.api.CooEvent
import cn.coostack.cooparticlesapi.event.api.EventCancelable
import net.minecraft.client.gui.screens.Screen

/**
 * 客户端界面 [Screen.mouseDragged] 输入。派发前取消可消费输入并阻止界面回调及后置事件。
 *
 * @property screen 本次输入的目标界面。
 * @property mouseX 界面横坐标。
 * @property mouseY 界面纵坐标。
 * @property mouseButton 鼠标键号。
 * @property dragX 水平拖动量。
 * @property dragY 垂直拖动量。
 */
class ClientScreenMouseDraggedPreEvent(
    val screen: Screen,
    val mouseX: Double,
    val mouseY: Double,
    val mouseButton: Int,
    val dragX: Double,
    val dragY: Double
) : CooEvent(), EventCancelable {
    override var isCancelled = false
}
