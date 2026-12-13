package cn.coostack.cooparticlesapi.mixin.events.entity.living;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.entity.living.MobSplitEvent;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** 调用局部列表区分未分裂与创建子实体全部失败，嵌套移除不会覆盖外层列表。 */
@Mixin(Slime.class)
abstract class SlimeSplitMixin {
    @Inject(method = "remove(Lnet/minecraft/world/entity/Entity$RemovalReason;)V", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/util/RandomSource;nextInt(I)I"))
    private void beginSplit(Entity.RemovalReason reason, CallbackInfo ci, @Share("children") LocalRef<List<Mob>> children) {
        children.set(new ArrayList<>());
    }

    @WrapOperation(method = "remove(Lnet/minecraft/world/entity/Entity$RemovalReason;)V", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean collectChild(Level level, Entity entity, Operation<Boolean> original, @Share("children") LocalRef<List<Mob>> children) {
        if (children.get() != null && entity instanceof Mob child) return children.get().add(child);
        return original.call(level, entity);
    }

    @Inject(method = "remove(Lnet/minecraft/world/entity/Entity$RemovalReason;)V", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Mob;remove(Lnet/minecraft/world/entity/Entity$RemovalReason;)V"))
    private void beforeParentRemoval(Entity.RemovalReason reason, CallbackInfo ci, @Share("children") LocalRef<List<Mob>> children) {
        if (children.get() == null) return;
        Mob parent = (Mob) (Object) this;
        publishSplit(parent, children.get(), parent.level()::addFreshEntity);
    }

    @Unique
    private static void publishSplit(Mob parent, List<Mob> children, Consumer<Mob> spawn) {
        if (!CooEventBus.call(new MobSplitEvent(parent, children)).isCancelled()) children.forEach(spawn);
    }
}
