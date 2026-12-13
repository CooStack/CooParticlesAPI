package cn.coostack.cooparticlesapi.event.events.client

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.screens.Screen

/**
 * 界面切换请求处理正常返回后。
 *
 * @param client 当前客户端。
 * @property screen 事件触发时实际界面，可能为空。
 * @property requested 请求界面，空值表示请求关闭。
 */
class ClientScreenChangePostEvent(
    client: Minecraft,
    val screen: Screen?,
    val requested: Screen?
) : ClientEvent(client)
