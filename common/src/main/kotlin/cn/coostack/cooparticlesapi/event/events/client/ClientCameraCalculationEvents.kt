package cn.coostack.cooparticlesapi.event.events.client

import cn.coostack.cooparticlesapi.event.api.CooEvent
import net.minecraft.client.Camera
import net.minecraft.world.entity.player.Player

/** 碰撞裁剪前的第三人称距离，原版会再乘一次实体缩放因子。 */
class ClientDetachedCameraDistanceEvent(
    val camera: Camera,
    val isCameraFlipped: Boolean,
    val entityScalingFactor: Float,
    var distance: Float
) : CooEvent()

/** 本次鼠标转向的原始灵敏度与平滑相机开关，修改不写回客户端设置。 */
class ClientCalculatePlayerTurnEvent(var mouseSensitivity: Double, var cinematicCameraEnabled: Boolean) : CooEvent()

/** 玩家移动、拉弓等造成的视野倍率。可改写缩放后的倍率，不改变相机基础视角。 */
class ClientComputeFovModifierEvent(
    val player: Player,
    val fovModifier: Float,
    var newFovModifier: Float
) : CooEvent()
