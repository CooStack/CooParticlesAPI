package cn.coostack.cooparticlesapi.event.events.client

import cn.coostack.cooparticlesapi.event.api.CooEvent
import net.minecraft.client.gui.screens.Screen

/**
 * 客户端界面 [Screen.mouseReleased] 输入。界面回调返回后派发，无论界面是否消费。
 *
 * @property screen 本次输入的目标界面。
 * @property mouseX 界面横坐标。
 * @property mouseY 界面纵坐标。
 * @property button 鼠标键号。
 * @property handled 界面回调原始返回值。
 * @property result 空值沿用界面结果，真或假分别强制消费或放行。
 */
class ClientScreenMouseButtonReleasedPostEvent(
    val screen: Screen,
    val mouseX: Double,
    val mouseY: Double,
    val button: Int,
    val handled: Boolean,
    var result: Boolean? = null
) : CooEvent()
