package cn.coostack.cooparticlesapi.event.events.client

import net.minecraft.client.Minecraft
import net.minecraft.client.player.KeyboardInput

/**
 * 键盘移动输入更新后，可调整输入状态。
 *
 * @param client 当前客户端。
 * @property input 本次更新的移动输入。
 * @property slow 是否减速。
 * @property factor 减速系数。
 */
class ClientMovementInputEvent(
    client: Minecraft,
    val input: KeyboardInput,
    val slow: Boolean,
    val factor: Float
) : ClientEvent(client)
