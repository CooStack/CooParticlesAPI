package cn.coostack.cooparticlesapi.mixin.events.entity.player;

import cn.coostack.cooparticlesapi.listener.PlayerFiles;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.level.storage.LevelResource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.Optional;

/** 单人房主直接应用世界存档，不经过普通玩家文件读取。 */
@Mixin(PlayerList.class)
abstract class OwnerStorageMixin {
    @Inject(method = "load", at = @At(value = "INVOKE", shift = At.Shift.AFTER,
            target = "Lnet/minecraft/server/level/ServerPlayer;load(Lnet/minecraft/nbt/CompoundTag;)V"))
    private void ownerLoaded(ServerPlayer player, CallbackInfoReturnable<Optional<CompoundTag>> cir) {
        PlayerFiles.loaded(player, player.server.getWorldPath(LevelResource.PLAYER_DATA_DIR).toFile(), player.getUUID().toString());
    }
}
