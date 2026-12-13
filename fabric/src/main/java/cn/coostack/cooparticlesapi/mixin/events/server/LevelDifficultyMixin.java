package cn.coostack.cooparticlesapi.mixin.events.server;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.server.DifficultyChangeEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.LevelSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LevelSettings.class)
abstract class LevelDifficultyMixin {
    @Inject(method = "withDifficulty", at = @At("HEAD"))
    private void coo$difficulty(Difficulty value, CallbackInfoReturnable<LevelSettings> info) {
        CooEventBus.call(new DifficultyChangeEvent(value, ((LevelSettings) (Object) this).difficulty()));
    }
}
