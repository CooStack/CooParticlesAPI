package cn.coostack.cooparticlesapi.mixin.events.world;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.world.server.CreateSpawnPositionEvent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.ServerLevelData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 只在原版将要查找出生点的分支触发，保留调试世界的特殊处理。 */
@Mixin(MinecraftServer.class)
abstract class SpawnPositionMixin {
    @Inject(method = "setInitialSpawn(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/level/storage/ServerLevelData;ZZ)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerChunkCache;randomState()Lnet/minecraft/world/level/levelgen/RandomState;"), cancellable = true)
    private static void selectSpawn(ServerLevel world, ServerLevelData data, boolean bonusChest, boolean debug, CallbackInfo ci) {
        if (CooEventBus.call(new CreateSpawnPositionEvent(world, data)).isCancelled()) ci.cancel();
    }
}
