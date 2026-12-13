package cn.coostack.cooparticlesapi.mixin.events.entity.player;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.entity.player.PermissionsChangedEvent;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerList.class)
abstract class PlayerPermissionsMixin {
    @Inject(method = "op", at = @At("HEAD"), cancellable = true)
    private void beforeGrant(GameProfile profile, CallbackInfo ci) {
        checkOperatorChange(profile, ((PlayerList) (Object) this).getServer().getOperatorUserPermissionLevel(), ci);
    }

    @Inject(method = "deop", at = @At("HEAD"), cancellable = true)
    private void beforeRevoke(GameProfile profile, CallbackInfo ci) {
        checkOperatorChange(profile, 0, ci);
    }

    @Unique
    private void checkOperatorChange(GameProfile profile, int level, CallbackInfo ci) {
        PlayerList list = (PlayerList) (Object) this;
        ServerPlayer player = list.getPlayer(profile.getId());
        if (player == null) return;
        int oldLevel = list.getServer().getProfilePermissions(profile);
        if (level == oldLevel) return;
        PermissionsChangedEvent event = new PermissionsChangedEvent(player, level, oldLevel);
        CooEventBus.call(event);
        if (event.isCancelled()) ci.cancel();
    }
}
