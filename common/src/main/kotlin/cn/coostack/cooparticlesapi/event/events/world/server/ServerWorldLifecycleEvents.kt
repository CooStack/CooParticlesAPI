package cn.coostack.cooparticlesapi.event.events.world.server

import cn.coostack.cooparticlesapi.event.api.EventCancelable
import cn.coostack.cooparticlesapi.event.events.world.ServerWorldEvent
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.storage.ServerLevelData

/** 服务端加载 [world] 时通知，此时初始区块不一定已就绪。 */
class ServerWorldLoadEvent(world: ServerLevel) : ServerWorldEvent(world, world.server)

/** 服务端卸载 [world] 时通知，监听器应释放对该世界的引用。 */
class ServerWorldUnloadEvent(world: ServerLevel) : ServerWorldEvent(world, world.server)

/** 服务端提交 [world] 的保存操作后通知，不保证异步写盘已经完成。 */
class ServerWorldSaveEvent(world: ServerLevel) : ServerWorldEvent(world, world.server)

/** 服务端为 [world] 选择初始出生点前触发。取消时由监听器负责在 [settings] 中设置出生点。 */
class CreateSpawnPositionEvent(world: ServerLevel, val settings: ServerLevelData) :
    ServerWorldEvent(world, world.server), EventCancelable {
    /** 是否跳过原版出生点选择。 */
    override var isCancelled = false
}

/** 服务端在 [world] 睡眠结束准备跳至 [targetTime] 时触发，时间单位为游戏刻。 */
class SleepFinishedTimeEvent(world: ServerLevel, targetTime: Long) : ServerWorldEvent(world, world.server) {
    /** 触发时的昼夜时间，作为可写入时间的下限。 */
    private val minimumTime = world.dayTime

    /** 醒来后的绝对昼夜时间，早于当前时间的赋值会被忽略。 */
    var newTime = targetTime
        set(value) {
            if (value >= minimumTime) field = value
        }
}
