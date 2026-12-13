package cn.coostack.cooparticlesapi.mixin.events.entity.living;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.entity.living.*;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.ServerLevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 监听生物目标、消失检查、生成与转换。 */
@Mixin(Mob.class)
abstract class MobActionsMixin {
    @Inject(method = "setTarget(Lnet/minecraft/world/entity/LivingEntity;)V", at = @At("HEAD"), cancellable = true)
    private void beforeTarget(LivingEntity target, CallbackInfo ci) {
        Mob mob = (Mob) (Object) this;
        LivingEntity previous = mob.getTarget();
        if (previous != target && CooEventBus.call(new LivingChangeTargetEvent(mob, previous, target)).isCancelled()) {
            ci.cancel();
        }
    }


    @Inject(method = "convertTo(Lnet/minecraft/world/entity/EntityType;Z)Lnet/minecraft/world/entity/Mob;", at = @At("HEAD"), cancellable = true)
    private void beforeConversion(EntityType<?> type, boolean keepEquipment, CallbackInfoReturnable<Mob> cir) {
        Mob mob = (Mob) (Object) this;
        var event = CooEventBus.call(new LivingConversionPreEvent(mob, type, keepEquipment));
        Integer ticks = event.getConversionTimer();
        if (ticks != null) {
            if (type == EntityType.VILLAGER && mob instanceof VillagerConversionAccessor timer) timer.setCureConversionTime(ticks);
            else if (type == EntityType.STRAY && mob instanceof SkeletonConversionAccessor timer) timer.setFreezeConversionTime(ticks);
            else if (type == EntityType.ZOGLIN && mob instanceof HoglinConversionAccessor timer) timer.setHoglinConversionTime(ticks);
            else if (type == EntityType.ZOMBIFIED_PIGLIN && mob instanceof PiglinConversionAccessor timer) timer.setPiglinConversionTime(ticks);
            else if ((type == EntityType.DROWNED || type == EntityType.ZOMBIE) && mob instanceof ZombieConversionAccessor timer) timer.setWaterConversionTime(ticks);
        }
        if (event.isCancelled()) {
            cir.setReturnValue(null);
        }
    }

    @Inject(method = "convertTo(Lnet/minecraft/world/entity/EntityType;Z)Lnet/minecraft/world/entity/Mob;", at = @At("RETURN"))
    private void afterConversion(EntityType<?> type, boolean keepEquipment, CallbackInfoReturnable<Mob> cir) {
        if (cir.getReturnValue() != null) {
            CooEventBus.call(new LivingConversionPostEvent((Mob) (Object) this, cir.getReturnValue()));
        }
    }
}
