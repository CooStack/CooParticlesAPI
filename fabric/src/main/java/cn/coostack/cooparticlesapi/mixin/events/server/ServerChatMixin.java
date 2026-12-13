package cn.coostack.cooparticlesapi.mixin.events.server;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.server.ServerChatEvent;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** 只包装聊天广播，保留之后的刷屏检查。 */
@Mixin(ServerGamePacketListenerImpl.class)
abstract class ServerChatMixin {
    /** 展示内容变化时保留原消息的签名正文和过滤掩码。 */
    @WrapOperation(method = "broadcastChatMessage(Lnet/minecraft/network/chat/PlayerChatMessage;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/players/PlayerList;broadcastChatMessage(Lnet/minecraft/network/chat/PlayerChatMessage;Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/network/chat/ChatType$Bound;)V"))
    private void beforeChat(PlayerList players, PlayerChatMessage message, ServerPlayer player,
                            ChatType.Bound type, Operation<Void> original) {
        var content = message.decoratedContent();
        var event = CooEventBus.call(new ServerChatEvent(player, message.signedContent(), content));
        if (event.isCancelled()) return;
        var outgoing = event.getMessage() == content ? message : message.withUnsignedContent(event.getMessage());
        original.call(players, outgoing, player, type);
    }
}
