package cn.coostack.cooparticlesapi.mixin.events.entity;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.entity.EntityInvulnerabilityCheckEvent;
import cn.coostack.cooparticlesapi.event.events.entity.EntitySizeEvent;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Entity.class)
abstract class EntityChecksMixin {
    @Shadow private EntityDimensions dimensions;

    @ModifyExpressionValue(method = "<init>", at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/Entity;dimensions:Lnet/minecraft/world/entity/EntityDimensions;", opcode = Opcodes.GETFIELD))
    private EntityDimensions initialDimensions(EntityDimensions original) {
        dimensions = CooEventBus.call(new EntitySizeEvent((Entity) (Object) this, Pose.STANDING, original, original)).getNewSize();
        return dimensions;
    }

    @ModifyExpressionValue(method = "refreshDimensions", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getDimensions(Lnet/minecraft/world/entity/Pose;)Lnet/minecraft/world/entity/EntityDimensions;"))
    private EntityDimensions refreshSize(EntityDimensions original, @Local Pose pose) {
        return CooEventBus.call(new EntitySizeEvent((Entity) (Object) this, pose, dimensions, original)).getNewSize();
    }

    @ModifyReturnValue(method = "isInvulnerableTo", at = @At("RETURN"))
    private boolean checkInvulnerability(boolean original, DamageSource source) {
        return CooEventBus.call(new EntityInvulnerabilityCheckEvent((Entity) (Object) this, source, original, original)).isInvulnerable();
    }
}
