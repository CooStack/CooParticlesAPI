package cn.coostack.cooparticlesapi.mixin.events.server;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.entity.projectile.ProjectileImpactEvent;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 拦截经原版统一命中与偏转入口处理的投射物。 */
@Mixin(Projectile.class)
abstract class ProjectileImpactMixin {
    /** 被取消的命中不触发伤害、方块响应或偏转。 */
    @Inject(method = "hitTargetOrDeflectSelf(Lnet/minecraft/world/phys/HitResult;)Lnet/minecraft/world/entity/projectile/ProjectileDeflection;",
            at = @At("HEAD"), cancellable = true)
    private void beforeImpact(HitResult hit, CallbackInfoReturnable<ProjectileDeflection> cir) {
        if (hit.getType() == HitResult.Type.MISS) return;
        if (CooEventBus.call(new ProjectileImpactEvent((Projectile) (Object) this, hit)).isCancelled()) {
            cir.setReturnValue(ProjectileDeflection.NONE);
        }
    }
}
