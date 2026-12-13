package cn.coostack.cooparticlesapi.mixin.events.entity.living;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.entity.living.AnimalBreedEvent;
import cn.coostack.cooparticlesapi.event.events.entity.living.AnimalInLoveEvent;
import cn.coostack.cooparticlesapi.event.events.entity.living.BabyEntitySpawnEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 繁殖尝试与繁殖结算分开发送。 */
@Mixin(Animal.class)
abstract class AnimalBreedingMixin {
    @Inject(method = "setInLove(Lnet/minecraft/world/entity/player/Player;)V", at = @At("HEAD"), cancellable = true)
    private void beforeLove(Player player, CallbackInfo ci) {
        if (CooEventBus.call(new AnimalInLoveEvent((Animal) (Object) this, player)).isCancelled()) ci.cancel();
    }

    @Inject(method = "spawnChildFromBreeding(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/animal/Animal;)V", at = @At("HEAD"), cancellable = true)
    private void beforeBreed(ServerLevel level, Animal partner, CallbackInfo ci) {
        if (CooEventBus.call(new AnimalBreedEvent((Animal) (Object) this, partner)).isCancelled()) ci.cancel();
    }

    @Inject(method = "finalizeSpawnChildFromBreeding(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/animal/Animal;Lnet/minecraft/world/entity/AgeableMob;)V", at = @At("HEAD"))
    private void onBaby(ServerLevel level, Animal partner, AgeableMob child, CallbackInfo ci) {
        CooEventBus.call(new BabyEntitySpawnEvent((Animal) (Object) this, partner, child));
    }
}
