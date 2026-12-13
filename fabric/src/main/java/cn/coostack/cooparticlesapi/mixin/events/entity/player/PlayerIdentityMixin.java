package cn.coostack.cooparticlesapi.mixin.events.entity.player;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.entity.player.PlayerFlyableFallEvent;
import cn.coostack.cooparticlesapi.event.events.entity.player.PlayerNameFormatEvent;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
abstract class PlayerIdentityMixin {
    @ModifyExpressionValue(method = "getDisplayName", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getName()Lnet/minecraft/network/chat/Component;"))
    private Component formatPlayerName(Component name) {
        PlayerNameFormatEvent event = new PlayerNameFormatEvent((Player) (Object) this, name, name);
        CooEventBus.call(event);
        return event.getDisplayName();
    }

    @Inject(method = "causeFallDamage", at = @At(value = "RETURN", ordinal = 0))
    private void notifyFlyableFall(float distance, float multiplier, DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        CooEventBus.call(new PlayerFlyableFallEvent((Player) (Object) this, distance, multiplier));
    }
}
