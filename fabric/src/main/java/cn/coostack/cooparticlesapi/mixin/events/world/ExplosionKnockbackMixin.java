package cn.coostack.cooparticlesapi.mixin.events.world;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.world.ExplosionKnockbackEvent;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Explosion.class)
abstract class ExplosionKnockbackMixin {
    @Shadow @Final private Level level;

    @ModifyVariable(method = "explode", at = @At("STORE"), index = 28)
    private Vec3 velocity(Vec3 value, @Local(index = 13) Entity entity) {
        return CooEventBus.call(new ExplosionKnockbackEvent(level, (Explosion) (Object) this, entity, value)).getKnockbackVelocity();
    }
}
