package cn.coostack.cooparticlesapi.event.events.client

import cn.coostack.cooparticlesapi.event.api.CooEvent
import cn.coostack.cooparticlesapi.event.api.EventCancelable
import net.minecraft.client.gui.screens.Screen

/**
 * 客户端界面 [Screen.keyReleased] 输入。派发前取消可消费输入并阻止界面回调及后置事件。
 *
 * @property screen 本次输入的目标界面。
 * @property keyCode 键码。
 * @property scanCode 扫描码。
 * @property modifiers 修饰键掩码。
 */
class ClientScreenKeyReleasedPreEvent(
    val screen: Screen,
    val keyCode: Int,
    val scanCode: Int,
    val modifiers: Int
) : CooEvent(), EventCancelable {
    override var isCancelled = false
}
