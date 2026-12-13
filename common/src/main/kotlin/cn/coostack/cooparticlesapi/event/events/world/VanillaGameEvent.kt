package cn.coostack.cooparticlesapi.event.events.world

import cn.coostack.cooparticlesapi.event.api.CooEvent
import cn.coostack.cooparticlesapi.event.api.EventCancelable
import net.minecraft.core.Holder
import net.minecraft.world.level.Level
import net.minecraft.world.level.gameevent.GameEvent
import net.minecraft.world.phys.Vec3

/** 原版游戏事件进入世界分发器前触发，取消后不会通知监听游戏事件的方块和实体。 */
class VanillaGameEvent(
    val level: Level,
    val vanillaEvent: Holder<GameEvent>,
    val position: Vec3,
    val context: GameEvent.Context
) : CooEvent(), EventCancelable {
    override var isCancelled = false
}
