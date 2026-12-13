package cn.coostack.cooparticlesapi.mixin.events.entity;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.entity.EntityTeleportEvent;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.projectile.ThrownEnderpearl;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** 仅拦截有效玩家连接，取消时保留末尾丢弃珍珠的处理。 */
@Mixin(ThrownEnderpearl.class)
class EnderPearlTeleportMixin {
    /** 事件只在本次命中栈帧共享，不污染其他珍珠或递归调用。 */
    @ModifyExpressionValue(method = "onHit(Lnet/minecraft/world/phys/HitResult;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/network/ServerGamePacketListenerImpl;isAcceptingMessages()Z"))
    private boolean pearl(boolean connected, @Local(index = 0) ThrownEnderpearl pearl, @Local(index = 4) ServerPlayer player,
                          @Local(argsOnly = true) HitResult hit, @Share("teleport") LocalRef<EntityTeleportEvent.EnderPearl> shared) {
        if (!connected) return false;
        var event = CooEventBus.call(new EntityTeleportEvent.EnderPearl(player, pearl.position(), pearl, 5F, hit));
        shared.set(event);
        return !event.isCancelled();
    }

    /** 只改玩家传送目标，不移动音效或非玩家落点。 */
    @ModifyExpressionValue(method = "onHit(Lnet/minecraft/world/phys/HitResult;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/projectile/ThrownEnderpearl;position()Lnet/minecraft/world/phys/Vec3;", ordinal = 0))
    private Vec3 pearlTarget(Vec3 position, @Share("teleport") LocalRef<EntityTeleportEvent.EnderPearl> shared) {
        return shared.get().getTarget();
    }

    /** 只改伤害量，不改变伤害来源。 */
    @ModifyArg(method = "onHit(Lnet/minecraft/world/phys/HitResult;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z"), index = 1)
    private float pearlDamage(float amount, @Share("teleport") LocalRef<EntityTeleportEvent.EnderPearl> shared) {
        return shared.get().getAttackDamage();
    }
}
