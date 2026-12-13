package cn.coostack.cooparticlesapi.mixin.events.world;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.world.PotentialSpawnsEvent;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.random.WeightedRandomList;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData;
import net.minecraft.world.level.chunk.ChunkGenerator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import java.util.ArrayList;

@Mixin(NaturalSpawner.class)
abstract class PotentialSpawnsMixin {
    @ModifyReturnValue(method = "mobsAt", at = @At("RETURN"))
    private static WeightedRandomList<SpawnerData> candidates(WeightedRandomList<SpawnerData> original, ServerLevel world,
            StructureManager structures, ChunkGenerator generator, MobCategory category, BlockPos pos) {
        var event = CooEventBus.call(new PotentialSpawnsEvent(world, category, pos, new ArrayList<>(original.unwrap())));
        if (event.isCancelled()) return WeightedRandomList.create();
        return original.unwrap().equals(event.getCandidates()) ? original : WeightedRandomList.create(event.getCandidates());
    }
}
