package cn.coostack.cooparticlesapi.mixin.events.entity.player;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.entity.player.PlayerAdvancementProgressEvent;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerAdvancements.class)
abstract class AdvancementProgressMixin {
    @Shadow private ServerPlayer player;

    @Shadow public abstract AdvancementProgress getOrStartProgress(AdvancementHolder advancement);

    @Inject(method = "award", at = @At(value = "INVOKE", target = "Ljava/util/Set;add(Ljava/lang/Object;)Z", remap = false, ordinal = 0, shift = At.Shift.AFTER))
    private void grant(AdvancementHolder advancement, String criterion, CallbackInfoReturnable<Boolean> cir) {
        CooEventBus.call(new PlayerAdvancementProgressEvent(player, advancement, getOrStartProgress(advancement), criterion, true));
    }

    @Inject(method = "revoke", at = @At(value = "INVOKE", target = "Ljava/util/Set;add(Ljava/lang/Object;)Z", remap = false, ordinal = 0, shift = At.Shift.AFTER))
    private void revoke(AdvancementHolder advancement, String criterion, CallbackInfoReturnable<Boolean> cir) {
        CooEventBus.call(new PlayerAdvancementProgressEvent(player, advancement, getOrStartProgress(advancement), criterion, false));
    }
}
