package cn.coostack.cooparticlesapi.mixin.events.entity.living;

import cn.coostack.cooparticlesapi.FabricSpawnInitialization;
import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.entity.living.MobDespawnEvent;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.Unique;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.ServerLevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 恢复普通刷怪笼等进入基础初始化时的兼容通知。 */
@Mixin(Mob.class)
abstract class MobInitializationMixin {
    /** 在和平难度及持久化判定之前给予监听器最终决定权。 */
    @Inject(method = "checkDespawn()V", at = @At("HEAD"), cancellable = true)
    private void beforeDespawn(CallbackInfo ci) {
        Mob mob = (Mob) (Object) this;
        if (!(mob.level() instanceof ServerLevelAccessor)) return;
        decideDespawn(mob, ci, mob::discard);
    }

    @Unique
    private static void decideDespawn(Mob mob, CallbackInfo ci, Runnable discard) {
        Boolean result = CooEventBus.call(new MobDespawnEvent(mob)).getResult();
        if (result == null) return;
        if (result) discard.run();
        else mob.setNoActionTime(0);
        ci.cancel();
    }

    @Inject(method = "finalizeSpawn(Lnet/minecraft/world/level/ServerLevelAccessor;Lnet/minecraft/world/DifficultyInstance;Lnet/minecraft/world/entity/MobSpawnType;Lnet/minecraft/world/entity/SpawnGroupData;)Lnet/minecraft/world/entity/SpawnGroupData;", at = @At("HEAD"))
    private void baseInitialization(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason,
                                    SpawnGroupData data, CallbackInfoReturnable<SpawnGroupData> cir) {
        FabricSpawnInitialization.notifyBase((Mob) (Object) this, level, difficulty, reason, data);
    }
}
