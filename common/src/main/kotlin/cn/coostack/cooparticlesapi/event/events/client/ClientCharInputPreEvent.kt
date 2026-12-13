package cn.coostack.cooparticlesapi.event.events.client

import cn.coostack.cooparticlesapi.event.api.EventCancelable
import net.minecraft.client.Minecraft

/**
 * 字符输入处理前。取消将跳过本次原版处理。
 *
 * @param client 当前客户端。
 * @property window 窗口句柄。
 * @property codePoint 字符码点。
 * @property mods 修饰键掩码。
 */
class ClientCharInputPreEvent(
    client: Minecraft,
    val window: Long,
    val codePoint: Int,
    val mods: Int
) : ClientEvent(client), EventCancelable {
    override var isCancelled = false
}
