package cn.coostack.cooparticlesapi.event.events.client

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.screens.Screen

/**
 * 界面初始化正常返回后。
 *
 * @param client 当前客户端。
 * @property screen 目标界面。
 * @property minecraft 初始化所属客户端。
 * @property width 界面宽度。
 * @property height 界面高度。
 */
class ClientScreenInitPostEvent(
    client: Minecraft,
    val screen: Screen,
    val minecraft: Minecraft,
    val width: Int,
    val height: Int
) : ClientEvent(client)
