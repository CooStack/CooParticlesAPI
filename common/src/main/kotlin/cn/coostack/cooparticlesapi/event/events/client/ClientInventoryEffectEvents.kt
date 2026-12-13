package cn.coostack.cooparticlesapi.event.events.client

import cn.coostack.cooparticlesapi.event.api.CooEvent
import cn.coostack.cooparticlesapi.event.api.EventCancelable
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen
import net.minecraft.network.chat.Component
import net.minecraft.world.effect.MobEffectInstance

/** 原版确定有足够宽度后发布。水平坐标以屏幕左边缘为原点，取消会跳过整列状态效果。 */
class ClientRenderInventoryMobEffectsEvent(
    val screen: Screen,
    val availableSpace: Int,
    var isCompact: Boolean,
    var horizontalOffset: Int
) : CooEvent(), EventCancelable {
    override var isCancelled = false
}

/** 紧凑模式下悬停图标时，可增删本次绘制的提示行。 */
class ClientGatherEffectScreenTooltipsEvent(
    val screen: EffectRenderingInventoryScreen<*>,
    val effectInstance: MobEffectInstance,
    val tooltip: MutableList<Component>
) : CooEvent()
