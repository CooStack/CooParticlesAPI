package cn.coostack.cooparticlesapi.event.events.client

import net.minecraft.client.Minecraft

/**
 * 原始按键处理正常返回后。
 *
 * @param client 当前客户端。
 * @property window 窗口句柄。
 * @property key 键码。
 * @property scanCode 扫描码。
 * @property action 按键动作。
 * @property mods 修饰键掩码。
 */
class ClientKeyInputPostEvent(
    client: Minecraft,
    val window: Long,
    val key: Int,
    val scanCode: Int,
    val action: Int,
    val mods: Int
) : ClientEvent(client)
