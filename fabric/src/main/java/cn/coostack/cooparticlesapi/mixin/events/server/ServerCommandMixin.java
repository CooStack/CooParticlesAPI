package cn.coostack.cooparticlesapi.mixin.events.server;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.server.CommandEvent;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.brigadier.ParseResults;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import org.spongepowered.asm.mixin.Mixin;

/** 在原版开始执行前同时处理命令取消和解析结果替换。 */
@Mixin(Commands.class)
abstract class ServerCommandMixin {
    /** 将本次解析结果限制在当前调用栈内，允许监听器嵌套执行命令。 */
    @WrapMethod(method = "performCommand(Lcom/mojang/brigadier/ParseResults;Ljava/lang/String;)V")
    private void beforeCommand(ParseResults<CommandSourceStack> parsed, String command, Operation<Void> original) {
        var event = CooEventBus.call(new CommandEvent(parsed));
        if (!event.isCancelled()) original.call(event.getParseResults(), command);
    }
}
