package cn.coostack.cooparticlesapi.event.events.client

import cn.coostack.cooparticlesapi.event.api.CooEvent
import cn.coostack.cooparticlesapi.event.api.EventCancelable

/**
 * 客户端普通聊天签名前触发，不处理命令。取消或返回空串将跳过发送。
 * @property originalMessage 发送入口的原文。
 * @property message 待签名内容，可能已由其他监听器修改。
 */
class ClientChatEvent(val originalMessage: String, var message: String) : CooEvent(), EventCancelable {
    override var isCancelled = false
}
