package cn.coostack.cooparticlesapi.mixin.events.world;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.world.ModifyCustomSpawnersEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.CustomSpawner;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.ArrayList;
import java.util.List;

@Mixin(ServerLevel.class)
abstract class CustomSpawnersMixin {
    @Shadow @Final @Mutable private List<CustomSpawner> customSpawners;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void configure(CallbackInfo callback) {
        var event = CooEventBus.call(new ModifyCustomSpawnersEvent((ServerLevel) (Object) this, new ArrayList<>(customSpawners)));
        customSpawners = List.copyOf(event.getCustomSpawners());
    }
}
