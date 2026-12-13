package cn.coostack.cooparticlesapi.event.events.client

import net.minecraft.client.Minecraft

/**
 * 字符输入处理正常返回后。
 *
 * @param client 当前客户端。
 * @property window 窗口句柄。
 * @property codePoint 字符码点。
 * @property mods 修饰键掩码。
 */
class ClientCharInputPostEvent(
    client: Minecraft,
    val window: Long,
    val codePoint: Int,
    val mods: Int
) : ClientEvent(client)
