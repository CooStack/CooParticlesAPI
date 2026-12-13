package cn.coostack.cooparticlesapi.mixin.events.entity.player;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.entity.player.*;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 补齐 Fabric 未提供的玩家同步事件，经验增量只改写当前调用的参数。 */
@Mixin(Player.class)
abstract class PlayerActionsMixin {
    @Inject(method = "tick", at = @At("HEAD"))
    private void beforeTick(CallbackInfo ci) {
        CooEventBus.call(new PlayerPreTickEvent((Player) (Object) this));
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void afterTick(CallbackInfo ci) {
        CooEventBus.call(new PlayerPostTickEvent((Player) (Object) this));
    }

    @Inject(method = "attack", at = @At("HEAD"), cancellable = true)
    private void attackTarget(Entity target, CallbackInfo ci) {
        if (CooEventBus.call(new PlayerAttackEntityEvent((Player) (Object) this, target)).isCancelled()) ci.cancel();
    }

    @Inject(method = "stopSleepInBed", at = @At("HEAD"))
    private void wake(boolean immediately, boolean updateLevel, CallbackInfo ci) {
        CooEventBus.call(new PlayerWakeUpEvent((Player) (Object) this, immediately, updateLevel));
    }

    @Inject(method = "giveExperiencePoints", at = @At("HEAD"), cancellable = true)
    private void changeXp(CallbackInfo ci, @Local(argsOnly = true) LocalIntRef amount) {
        var event = CooEventBus.call(new PlayerXpChangeEvent((Player) (Object) this, amount.get()));
        if (event.isCancelled()) ci.cancel();
        else amount.set(event.getAmount());
    }

    @Inject(method = "giveExperienceLevels", at = @At("HEAD"), cancellable = true)
    private void changeLevels(CallbackInfo ci, @Local(argsOnly = true) LocalIntRef levels) {
        var event = CooEventBus.call(new PlayerLevelChangeEvent((Player) (Object) this, levels.get()));
        if (event.isCancelled()) ci.cancel();
        else levels.set(event.getLevels());
    }

    @Inject(method = "getDestroySpeed", at = @At("RETURN"), cancellable = true)
    private void breakSpeed(BlockState state, CallbackInfoReturnable<Float> cir) {
        var event = CooEventBus.call(new PlayerBreakSpeedEvent((Player) (Object) this, state, cir.getReturnValueF()));
        cir.setReturnValue(event.isCancelled() ? 0F : event.getNewSpeed());
    }

    @Inject(method = "hasCorrectToolForDrops", at = @At("RETURN"), cancellable = true)
    private void harvest(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        var event = new PlayerHarvestCheckEvent((Player) (Object) this, state, cir.getReturnValueZ());
        cir.setReturnValue(CooEventBus.call(event).getCanHarvest());
    }
}
