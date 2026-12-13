package cn.coostack.cooparticlesapi.mixin.events.client;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.client.ClientGatherEffectScreenTooltipsEvent;
import cn.coostack.cooparticlesapi.event.events.client.ClientRenderInventoryMobEffectsEvent;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(EffectRenderingInventoryScreen.class)
public class ClientInventoryEffectsMixin {
    @Inject(method = "renderEffects", at = @At(value = "INVOKE", target = "Ljava/util/Collection;size()I", ordinal = 0, remap = false), cancellable = true)
    private void coo$layout(CallbackInfo ci, @Local(index = 4) LocalIntRef x,
                            @Local(index = 5) int available, @Local(index = 7) LocalBooleanRef full) {
        var event = CooEventBus.call(new ClientRenderInventoryMobEffectsEvent(
                (EffectRenderingInventoryScreen<?>) (Object) this, available, !full.get(), x.get()));
        if (event.isCancelled()) ci.cancel();
        full.set(!event.isCompact());
        x.set(event.getHorizontalOffset());
    }

    @ModifyArg(method = "renderEffects", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;renderTooltip(Lnet/minecraft/client/gui/Font;Ljava/util/List;Ljava/util/Optional;II)V"), index = 1)
    private List<Component> coo$tooltip(List<Component> original, @Local(index = 11) MobEffectInstance effect) {
        return CooEventBus.call(new ClientGatherEffectScreenTooltipsEvent(
                (EffectRenderingInventoryScreen<?>) (Object) this, effect, new ArrayList<>(original))).getTooltip();
    }
}
