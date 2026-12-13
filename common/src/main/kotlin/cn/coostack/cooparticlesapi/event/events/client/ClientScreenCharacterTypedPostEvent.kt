package cn.coostack.cooparticlesapi.event.events.client

import cn.coostack.cooparticlesapi.event.api.CooEvent
import net.minecraft.client.gui.screens.Screen

/**
 * 客户端界面 [Screen.charTyped] 输入。仅在界面未消费时派发。
 *
 * @property screen 本次输入的目标界面。
 * @property codePoint 单个UTF-16代码单元。
 * @property modifiers 修饰键掩码。
 */
class ClientScreenCharacterTypedPostEvent(
    val screen: Screen,
    val codePoint: Char,
    val modifiers: Int
) : CooEvent()
