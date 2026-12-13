package cn.coostack.cooparticlesapi.mixin.events.world;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.world.ExplosionDetonateEvent;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

/** 在原版开始遍历实体前公开可修改的目标列表。 */
@Mixin(Explosion.class)
abstract class ExplosionTargetsMixin {
    /** 爆炸所属世界。 */
    @Shadow @Final private Level level;

    /** @return 原版收集的实体列表，包含同步监听器的修改。 */
    @ModifyExpressionValue(method = "explode()V", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;getEntities(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;)Ljava/util/List;"))
    private List<Entity> collectTargets(List<Entity> targets) {
        Explosion explosion = (Explosion) (Object) this;
        CooEventBus.call(new ExplosionDetonateEvent(level, explosion, targets, explosion.getToBlow()));
        return targets;
    }
}
