package cn.coostack.cooparticlesapi.mixin.events.world;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.world.ChunkUnwatchEvent;
import cn.coostack.cooparticlesapi.event.events.world.ChunkWatchEvent;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 仅在区块实际进入发送队列后和退出跟踪前通知服务端。 */
@Mixin(ChunkMap.class)
abstract class ChunkTrackingMixin {
    @Inject(method = "markChunkPendingToSend(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/world/level/chunk/LevelChunk;)V", at = @At("TAIL"))
    private static void watch(ServerPlayer player, LevelChunk chunk, CallbackInfo ci) {
        CooEventBus.call(new ChunkWatchEvent(player, player.serverLevel(), chunk));
    }

    @Inject(method = "dropChunk(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/world/level/ChunkPos;)V", at = @At("HEAD"))
    private static void unwatch(ServerPlayer player, ChunkPos pos, CallbackInfo ci) {
        CooEventBus.call(new ChunkUnwatchEvent(player, player.serverLevel(), pos));
    }
}
