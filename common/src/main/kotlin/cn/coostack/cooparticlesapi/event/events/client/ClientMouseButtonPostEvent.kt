package cn.coostack.cooparticlesapi.event.events.client

import net.minecraft.client.Minecraft

/**
 * 鼠标按键处理正常返回后。
 *
 * @param client 当前客户端。
 * @property window 窗口句柄。
 * @property button 按键编号。
 * @property action 按键动作。
 * @property mods 修饰键掩码。
 */
class ClientMouseButtonPostEvent(
    client: Minecraft,
    val window: Long,
    val button: Int,
    val action: Int,
    val mods: Int
) : ClientEvent(client)
