package cn.coostack.cooparticlesapi.mixin.events.entity.living;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.entity.living.BabyEntitySpawnPreEvent;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.animal.Animal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Animal.class)
abstract class AnimalOffspringMixin {
    @ModifyExpressionValue(method = "spawnChildFromBreeding", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/animal/Animal;getBreedOffspring(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/AgeableMob;)Lnet/minecraft/world/entity/AgeableMob;"))
    private AgeableMob offspring(AgeableMob child, @Local(argsOnly = true) Animal partner) {
        Animal first = (Animal) (Object) this;
        var event = CooEventBus.call(new BabyEntitySpawnPreEvent(first, partner, child));
        if (!event.isCancelled()) return event.getChild();
        first.setAge(6000);
        partner.setAge(6000);
        first.resetLove();
        partner.resetLove();
        return null;
    }
}
