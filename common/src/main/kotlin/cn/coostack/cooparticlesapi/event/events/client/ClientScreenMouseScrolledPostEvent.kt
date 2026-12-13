package cn.coostack.cooparticlesapi.event.events.client

import cn.coostack.cooparticlesapi.event.api.CooEvent
import net.minecraft.client.gui.screens.Screen

/**
 * 客户端界面 [Screen.mouseScrolled] 输入。仅在界面未消费时派发。
 *
 * @property screen 本次输入的目标界面。
 * @property mouseX 界面横坐标。
 * @property mouseY 界面纵坐标。
 * @property scrollDeltaX 水平滚动量。
 * @property scrollDeltaY 垂直滚动量。
 */
class ClientScreenMouseScrolledPostEvent(
    val screen: Screen,
    val mouseX: Double,
    val mouseY: Double,
    val scrollDeltaX: Double,
    val scrollDeltaY: Double
) : CooEvent()
