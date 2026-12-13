package cn.coostack.cooparticlesapi.mixin.events.client;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.client.ClientChatReceivedEvent;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Cancellable;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.Util;
import net.minecraft.client.GuiMessageTag;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.multiplayer.chat.ChatListener;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.chat.PlayerChatMessage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 在消息屏蔽检查之后分发，不把聊天栏的其他本地文本误判为网络消息。 */
@Mixin(ChatListener.class)
public class ClientChatReceiveMixin {
    /** 未过滤和部分过滤分支互斥，保留原始签名、信任标签和消息确认流程。 */
    @WrapOperation(method = "showMessageToPlayer", require = 2,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ChatComponent;addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/GuiMessageTag;)V"))
    private void cooparticlesapi$player(ChatComponent chat, Component text, MessageSignature signature,
            GuiMessageTag tag, Operation<Void> original, @Local(argsOnly = true) ChatType.Bound type,
            @Local(argsOnly = true) PlayerChatMessage message, @Cancellable CallbackInfoReturnable<Boolean> cir) {
        var event = CooEventBus.call(new ClientChatReceivedEvent.Player(type, text, message, message.sender()));
        if (event.isCancelled()) cir.setReturnValue(false);
        else original.call(chat, event.getMessage(), signature, tag);
    }

    /** 伪装聊天只替换展示内容，不覆盖原版用于日志及朗读的组件。 */
    @WrapOperation(method = "method_45745", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/components/ChatComponent;addMessage(Lnet/minecraft/network/chat/Component;)V"))
    private void cooparticlesapi$disguised(ChatComponent chat, Component text, Operation<Void> original,
            @Local(argsOnly = true) ChatType.Bound type, @Cancellable CallbackInfoReturnable<Boolean> cir) {
        var event = CooEventBus.call(new ClientChatReceivedEvent(type, text, Util.NIL_UUID));
        if (event.isCancelled()) cir.setReturnValue(false);
        else original.call(chat, event.getMessage());
    }

    /** 两个互斥的显示分支都在首次读取界面字段时更新系统消息参数。 */
    @Inject(method = "handleSystemMessage", cancellable = true, require = 2,
            at = @At(value = "FIELD", target = "Lnet/minecraft/client/Minecraft;gui:Lnet/minecraft/client/gui/Gui;"))
    private void cooparticlesapi$system(Component message, boolean overlay, CallbackInfo ci,
            @Local(argsOnly = true) LocalRef<Component> text) {
        var event = CooEventBus.call(new ClientChatReceivedEvent.System(message, overlay));
        if (event.isCancelled()) ci.cancel();
        else text.set(event.getMessage());
    }
}
