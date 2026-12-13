package cn.coostack.cooparticlesapi.mixin.events.server;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.server.OnDatapackSyncEvent;
import net.minecraft.network.Connection;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerList.class)
abstract class DatapackSyncMixin {
    @Inject(method = "placeNewPlayer", at = @At(value = "NEW", target = "net/minecraft/network/protocol/game/ClientboundUpdateRecipesPacket"))
    private void coo$login(Connection connection, ServerPlayer player, CommonListenerCookie cookie, CallbackInfo info) {
        CooEventBus.call(new OnDatapackSyncEvent((PlayerList) (Object) this, player));
    }

    @Inject(method = "reloadResources", at = @At(value = "NEW", target = "net/minecraft/network/protocol/common/ClientboundUpdateTagsPacket"))
    private void coo$reload(CallbackInfo info) {
        CooEventBus.call(new OnDatapackSyncEvent((PlayerList) (Object) this, null));
    }
}
