package cn.coostack.cooparticlesapi.mixin.events.client;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.server.DifficultyChangeEvent;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.Difficulty;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLevel.ClientLevelData.class)
abstract class ClientDifficultyMixin {
    @Inject(method = "setDifficulty", at = @At("HEAD"))
    private void coo$difficulty(Difficulty value, CallbackInfo info) {
        CooEventBus.call(new DifficultyChangeEvent(value, ((ClientLevel.ClientLevelData) (Object) this).getDifficulty()));
    }
}
