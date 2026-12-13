package cn.coostack.cooparticlesapi.event.events.client

import cn.coostack.cooparticlesapi.event.api.CooEvent
import net.minecraft.client.gui.screens.Screen

/**
 * 客户端界面 [Screen.mouseDragged] 输入。仅在界面未消费时派发。
 *
 * @property screen 本次输入的目标界面。
 * @property mouseX 界面横坐标。
 * @property mouseY 界面纵坐标。
 * @property mouseButton 鼠标键号。
 * @property dragX 水平拖动量。
 * @property dragY 垂直拖动量。
 */
class ClientScreenMouseDraggedPostEvent(
    val screen: Screen,
    val mouseX: Double,
    val mouseY: Double,
    val mouseButton: Int,
    val dragX: Double,
    val dragY: Double
) : CooEvent()
