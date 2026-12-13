package cn.coostack.cooparticlesapi.event.events.client

import cn.coostack.cooparticlesapi.event.api.CooEvent
import cn.coostack.cooparticlesapi.event.api.EventCancelable
import com.mojang.datafixers.util.Either
import net.minecraft.network.chat.FormattedText
import net.minecraft.world.inventory.tooltip.TooltipComponent
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner
import net.minecraft.world.item.ItemStack

/** 客户端提示布局阶段，不负责生成物品文本。 */
sealed class RenderTooltipEvent : CooEvent() {
    /**
     * 提示换行前收集文字与图像，取消会跳过后续布局及配色。
     * @property itemStack 当前物品，无关联时为空栈。
     * @property screenWidth 界面宽度。
     * @property screenHeight 界面高度。
     * @property tooltipElements 有序可变列表，左值为文字，右值为提示组件。
     * @property maxWidth 正数限制文字宽度，非正数按屏幕空间决定。
     */
    class GatherComponents(
        val itemStack: ItemStack, val screenWidth: Int, val screenHeight: Int,
        val tooltipElements: MutableList<Either<FormattedText, TooltipComponent>>, var maxWidth: Int = -1
    ) : CooEvent(), EventCancelable {
        override var isCancelled = false
    }

    /** 定位后、绘制前的提示配色。四个颜色均为打包的 ARGB，仅作用于当前提示。 */
    class Color(
        val itemStack: ItemStack, val graphics: GuiGraphics, val x: Int, val y: Int,
        val font: Font, val components: List<ClientTooltipComponent>,
        val originalBackgroundStart: Int, val originalBackgroundEnd: Int,
        val originalBorderStart: Int, val originalBorderEnd: Int
    ) : RenderTooltipEvent() {
        var backgroundStart = originalBackgroundStart
        var backgroundEnd = originalBackgroundEnd
        var borderStart = originalBorderStart
        var borderEnd = originalBorderEnd

        /** 同时设置上下背景色。 */
        fun setBackground(color: Int) {
            backgroundStart = color
            backgroundEnd = color
        }
    }

    /**
     * 在测量非空提示前触发，取消会跳过本次绘制。
     * @property itemStack 当前物品，无关联物品时为空栈。
     * @property graphics 本次绘制上下文。
     * @property x 定位器使用的水平锚点。
     * @property y 定位器使用的垂直锚点。
     * @property screenWidth 界面宽度。
     * @property screenHeight 界面高度。
     * @property font 测量及绘制使用的字体。
     * @property components 本次布局的只读组件列表。
     * @property tooltipPositioner 当前定位器。
     */
    class Pre(
        val itemStack: ItemStack, val graphics: GuiGraphics, var x: Int, var y: Int,
        val screenWidth: Int, val screenHeight: Int, var font: Font,
        val components: List<ClientTooltipComponent>, val tooltipPositioner: ClientTooltipPositioner
    ) : RenderTooltipEvent(), EventCancelable {
        override var isCancelled = false
    }
}
