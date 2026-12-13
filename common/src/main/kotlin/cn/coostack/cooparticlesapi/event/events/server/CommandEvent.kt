package cn.coostack.cooparticlesapi.event.events.server

import cn.coostack.cooparticlesapi.event.api.EventCancelable
import com.mojang.brigadier.ParseResults
import net.minecraft.commands.CommandSourceStack

/**
 * 命令解析后、执行前同步派发。替换解析结果时应保留原命令源的权限边界。
 * @property parseResults 即将执行的命令解析结果，事件的服务器取自初始命令源
 */
class CommandEvent(var parseResults: ParseResults<CommandSourceStack>) :
    ServerEvent(parseResults.context.source.server), EventCancelable {
    /** 取消后跳过本次命令执行。 */
    override var isCancelled = false
}
