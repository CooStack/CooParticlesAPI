package cn.coostack.cooparticlesapi.mixin.events.entity.living;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.entity.living.AnimalTamePreEvent;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.animal.*;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({Parrot.class, Ocelot.class})
abstract class AnimalTameRollMixin {
    @ModifyExpressionValue(method = "mobInteract", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextInt(I)I"))
    private int tameRoll(int roll, @Local(argsOnly = true) Player player) {
        if (roll != 0) return roll;
        return CooEventBus.call(new AnimalTamePreEvent((Animal) (Object) this, player)).isCancelled() ? 1 : 0;
    }
}

@Mixin(Cat.class)
abstract class CatTameMixin {
    @ModifyExpressionValue(method = "tryToTame", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextInt(I)I"))
    private int tameRoll(int roll, @Local(argsOnly = true) Player player) {
        return roll == 0 && CooEventBus.call(new AnimalTamePreEvent((Animal) (Object) this, player)).isCancelled() ? 1 : roll;
    }
}

@Mixin(Wolf.class)
abstract class WolfTameMixin {
    @ModifyExpressionValue(method = "tryToTame", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextInt(I)I"))
    private int tameRoll(int roll, @Local(argsOnly = true) Player player) {
        return roll == 0 && CooEventBus.call(new AnimalTamePreEvent((Animal) (Object) this, player)).isCancelled() ? 1 : roll;
    }
}
