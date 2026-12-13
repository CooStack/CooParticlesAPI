package cn.coostack.cooparticlesapi.mixin.events.entity.player;

import cn.coostack.cooparticlesapi.listener.PlayerFiles;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.PlayerDataStorage;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.io.File;
import java.util.Optional;

/** 只在成功取得数据或完成替换调用后通知。 */
@Mixin(PlayerDataStorage.class)
abstract class PlayerStorageMixin {
    @Shadow @Final private File playerDir;

    @Inject(method = "load(Lnet/minecraft/world/entity/player/Player;)Ljava/util/Optional;", at = @At("RETURN"))
    private void loaded(Player player, CallbackInfoReturnable<Optional<CompoundTag>> cir) {
        if (cir.getReturnValue().isPresent()) PlayerFiles.loaded(player, playerDir, player.getStringUUID());
    }

    @Inject(method = "save", at = @At(value = "INVOKE", shift = At.Shift.AFTER,
            target = "Lnet/minecraft/Util;safeReplaceFile(Ljava/nio/file/Path;Ljava/nio/file/Path;Ljava/nio/file/Path;)V"))
    private void saved(Player player, CallbackInfo ci) {
        PlayerFiles.saved(player, playerDir, player.getStringUUID());
    }
}
