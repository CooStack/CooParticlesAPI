package cn.coostack.cooparticlesapi.mixin.events.world;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.world.ChunkDataSaveEvent;
import cn.coostack.cooparticlesapi.event.events.world.ChunkTicketLevelUpdatedEvent;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.ChunkAccess;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 服务端区块写入和调度，保持调用线程与原版返回值。 */
@Mixin(ChunkMap.class)
class ChunkSchedulingMixin {
    /** 当前区块调度器所属世界。 */
    @Shadow @Final ServerLevel level;

    /** @return 交给原版异步写入的同一份标签，包含监听器变更。 */
    @ModifyExpressionValue(method = "save(Lnet/minecraft/world/level/chunk/ChunkAccess;)Z", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/chunk/storage/ChunkSerializer;write(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/level/chunk/ChunkAccess;)Lnet/minecraft/nbt/CompoundTag;"))
    private CompoundTag encoded(CompoundTag data, ChunkAccess chunk) {
        CooEventBus.call(new ChunkDataSaveEvent(level, chunk, data));
        return data;
    }

    /** 最后一个返回点排除了新旧票等级都超出加载范围的提前返回。 */
    @Inject(method = "updateChunkScheduling(JILnet/minecraft/server/level/ChunkHolder;I)Lnet/minecraft/server/level/ChunkHolder;", at = @At("TAIL"))
    private void ticket(long pos, int next, ChunkHolder previous, int old, CallbackInfoReturnable<ChunkHolder> cir) {
        if (old != next) CooEventBus.call(new ChunkTicketLevelUpdatedEvent(level, pos, old, next, cir.getReturnValue()));
    }
}
