package cn.coostack.cooparticlesapi.mixin.events.client;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.client.ClientChatEvent;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.client.multiplayer.ClientPacketListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 在签名及已读消息队列更新前改写原参数，不递归调用发送入口。 */
@Mixin(ClientPacketListener.class)
public class ClientChatSendMixin {
    @Inject(method = "sendChat(Ljava/lang/String;)V", at = @At("HEAD"), cancellable = true)
    private void cooparticlesapi$send(CallbackInfo ci, @Local(argsOnly = true) LocalRef<String> text) {
        var event = CooEventBus.call(new ClientChatEvent(text.get(), text.get()));
        if (event.isCancelled() || event.getMessage().isEmpty()) ci.cancel();
        else text.set(event.getMessage());
    }
}
