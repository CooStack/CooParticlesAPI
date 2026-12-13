package cn.coostack.cooparticlesapi.event.events.client

import cn.coostack.cooparticlesapi.event.api.CooEvent
import cn.coostack.cooparticlesapi.event.api.EventCancelable
import com.mojang.blaze3d.platform.Window
import net.minecraft.client.DeltaTracker
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.LerpingBossEvent

/** 单项 HUD 绘制上下文，区别于整层绘制。 */
sealed class CustomizeGuiOverlayEvent(val window: Window, val guiGraphics: GuiGraphics, val partialTick: DeltaTracker) : CooEvent() {
    /**
     * @property bossEvent 当前首领血条。
     * @property x 血条左上角横坐标。
     * @property y 血条左上角纵坐标。
     * @property increment 下一条的纵向增量，取消后仍生效。
     */
    class BossEventProgress(window: Window, graphics: GuiGraphics, delta: DeltaTracker,
        val bossEvent: LerpingBossEvent, val x: Int, val y: Int, var increment: Int
    ) : CustomizeGuiOverlayEvent(window, graphics, delta), EventCancelable {
        override var isCancelled = false
    }
}
