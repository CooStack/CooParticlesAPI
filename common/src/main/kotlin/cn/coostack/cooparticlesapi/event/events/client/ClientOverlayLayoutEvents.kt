package cn.coostack.cooparticlesapi.event.events.client

import cn.coostack.cooparticlesapi.event.api.CooEvent
import com.mojang.blaze3d.platform.Window
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.Camera
import net.minecraft.client.DeltaTracker
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.renderer.LevelRenderer
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.world.phys.EntityHitResult

/** 未展开聊天栏时，调整其在屏幕上的绝对左下角坐标。 */
class ClientChatLayoutEvent(
    val window: Window,
    val guiGraphics: GuiGraphics,
    val partialTick: DeltaTracker,
    var posX: Int,
    var posY: Int
) : CooEvent()

/** 调试界面绘制前修改本帧左右两列行文本。 */
class ClientDebugTextEvent(
    val window: Window,
    val guiGraphics: GuiGraphics,
    val partialTick: DeltaTracker,
    val left: MutableList<String>,
    val right: MutableList<String>
) : CooEvent()

/** 高亮阶段准星指向实体时的绘制上下文，原版不提供可取消的实体轮廓。 */
class ClientEntityHighlightEvent(
    val levelRenderer: LevelRenderer,
    val camera: Camera,
    val target: EntityHitResult,
    val deltaTracker: DeltaTracker,
    val poseStack: PoseStack,
    val multiBufferSource: MultiBufferSource
) : CooEvent()
