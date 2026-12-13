package cn.coostack.cooparticlesapi.mixin.events.client;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.client.ClientChatMessageEvent;
import cn.coostack.cooparticlesapi.event.events.client.ClientChatRenderPostEvent;
import cn.coostack.cooparticlesapi.event.events.client.ClientChatRenderPreEvent;
import net.minecraft.client.GuiMessageTag;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 将 ChatComponent 的客户端回调同步派发到公共事件总线。 */
@Mixin(ChatComponent.class)
public abstract class ChatComponentEventsMixin {
    /** 聊天栏添加消息前，仅影响本地展示。取消将跳过本次原版处理。 */
    @Inject(method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/GuiMessageTag;)V", at = @At("HEAD"), cancellable = true)
    private void cooparticlesapi$ClientChatMessageEvent(Component message, MessageSignature signature, GuiMessageTag tag, CallbackInfo ci) {
        if (CooEventBus.call(new ClientChatMessageEvent(Minecraft.getInstance(), message, signature, tag)).isCancelled()) {
            ci.cancel();
        }
    }

    /** 聊天栏绘制前。取消将跳过本次原版处理。 */
    @Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIIZ)V", at = @At("HEAD"), cancellable = true)
    private void cooparticlesapi$ClientChatRenderPreEvent(GuiGraphics graphics, int tick, int mouseX, int mouseY, boolean focused, CallbackInfo ci) {
        if (CooEventBus.call(new ClientChatRenderPreEvent(Minecraft.getInstance(), graphics, tick, mouseX, mouseY, focused)).isCancelled()) {
            ci.cancel();
        }
    }

    /** 聊天栏绘制正常返回后。 */
    @Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIIZ)V", at = @At("RETURN"))
    private void cooparticlesapi$ClientChatRenderPostEvent(GuiGraphics graphics, int tick, int mouseX, int mouseY, boolean focused, CallbackInfo ci) {
        CooEventBus.call(new ClientChatRenderPostEvent(Minecraft.getInstance(), graphics, tick, mouseX, mouseY, focused));
    }
}
