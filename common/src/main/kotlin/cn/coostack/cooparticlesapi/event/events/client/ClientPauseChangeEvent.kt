package cn.coostack.cooparticlesapi.event.events.client

import cn.coostack.cooparticlesapi.event.api.CooEvent
import cn.coostack.cooparticlesapi.event.api.EventCancelable

/** 仅在客户端暂停状态发生变化时派发，两个阶段的 [isPaused] 均为目标值。 */
sealed class ClientPauseChangeEvent(val isPaused: Boolean) : CooEvent() {
    /** 取消时保留原状态，不派发后置通知。 */
    class Pre(isPaused: Boolean) : ClientPauseChangeEvent(isPaused), EventCancelable {
        override var isCancelled = false
    }

    class Post(isPaused: Boolean) : ClientPauseChangeEvent(isPaused)
}
