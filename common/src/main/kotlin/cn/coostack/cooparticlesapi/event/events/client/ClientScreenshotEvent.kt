package cn.coostack.cooparticlesapi.event.events.client

import cn.coostack.cooparticlesapi.event.api.CooEvent
import cn.coostack.cooparticlesapi.event.api.EventCancelable
import com.mojang.blaze3d.platform.NativeImage
import net.minecraft.network.chat.Component
import java.io.File

/** 截图提交到写入线程前触发。图像由调用方管理，监听器不能关闭。消息可覆盖成功或取消提示。 */
class ClientScreenshotEvent(
    val image: NativeImage,
    var screenshotFile: File,
    var resultMessage: Component?
) : CooEvent(), EventCancelable {
    override var isCancelled = false
}
