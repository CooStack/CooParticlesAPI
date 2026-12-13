package cn.coostack.cooparticlesapi.mixin.events.entity.player;

import cn.coostack.cooparticlesapi.listener.RespawnPositions;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.level.portal.DimensionTransition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** 在构造新玩家之前替换目标，仅第一处缺失检查控制重生点复制。 */
@Mixin(PlayerList.class)
abstract class RespawnPositionMixin {
    @ModifyExpressionValue(method = "respawn", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerPlayer;findRespawnPositionAndUseSpawnBlock(ZLnet/minecraft/world/level/portal/DimensionTransition$PostDimensionTransition;)Lnet/minecraft/world/level/portal/DimensionTransition;"))
    private DimensionTransition selectRespawn(DimensionTransition original, ServerPlayer player, boolean fromEnd,
                                              @Share("copySpawn") LocalBooleanRef copy) {
        var event = RespawnPositions.select(player, original, fromEnd);
        copy.set(event.getCopyOriginalSpawnPosition());
        return event.getDimensionTransition();
    }

    @ModifyExpressionValue(method = "respawn", at = @At(value = "INVOKE", ordinal = 0,
            target = "Lnet/minecraft/world/level/portal/DimensionTransition;missingRespawnBlock()Z"))
    private boolean skipSpawnCopy(boolean missing, @Share("copySpawn") LocalBooleanRef copy) {
        return !copy.get();
    }
}
