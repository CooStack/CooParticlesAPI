package cn.coostack.cooparticlesapi.mixin.events.entity.living;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.entity.living.BabyEntitySpawnPreEvent;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Fox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "net.minecraft.world.entity.animal.Fox$FoxBreedGoal")
abstract class FoxOffspringMixin {
    @WrapOperation(method = "breed", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/animal/Animal;getBreedOffspring(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/AgeableMob;)Lnet/minecraft/world/entity/AgeableMob;"))
    private AgeableMob foxChild(Animal first, ServerLevel level, AgeableMob other, Operation<AgeableMob> original) {
        Animal second = (Animal) other;
        AgeableMob child = original.call(first, level, other);
        var event = CooEventBus.call(new BabyEntitySpawnPreEvent(first, second, child));
        if (!event.isCancelled()) return event.getChild() == null || event.getChild() instanceof Fox ? event.getChild() : child;
        first.setAge(6000);
        second.setAge(6000);
        first.resetLove();
        second.resetLove();
        return null;
    }
}
