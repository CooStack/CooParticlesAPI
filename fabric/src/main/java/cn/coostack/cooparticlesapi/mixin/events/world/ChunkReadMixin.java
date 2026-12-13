package cn.coostack.cooparticlesapi.mixin.events.world;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.world.ChunkDataLoadEvent;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ImposterProtoChunk;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.status.ChunkType;
import net.minecraft.world.level.chunk.storage.ChunkSerializer;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 解码成功后在当前线程发布，完整区块解包后交给监听器，不替换原版返回值。 */
@Mixin(ChunkSerializer.class)
abstract class ChunkReadMixin {
    /** 两个返回点分别对应完整区块和生成中的原型区块。 */
    @Inject(method = "read(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/ai/village/poi/PoiManager;Lnet/minecraft/world/level/chunk/storage/RegionStorageInfo;Lnet/minecraft/world/level/ChunkPos;Lnet/minecraft/nbt/CompoundTag;)Lnet/minecraft/world/level/chunk/ProtoChunk;",
            at = @At("RETURN"), require = 2)
    private static void decoded(ServerLevel world, PoiManager poi, RegionStorageInfo storage, ChunkPos pos,
                                CompoundTag data, CallbackInfoReturnable<ProtoChunk> cir) {
        ProtoChunk chunk = cir.getReturnValue();
        if (chunk instanceof ImposterProtoChunk wrapper) {
            CooEventBus.call(new ChunkDataLoadEvent(world, wrapper.getWrapped(), data, ChunkType.LEVELCHUNK));
        } else {
            CooEventBus.call(new ChunkDataLoadEvent(world, chunk, data, ChunkType.PROTOCHUNK));
        }
    }
}
