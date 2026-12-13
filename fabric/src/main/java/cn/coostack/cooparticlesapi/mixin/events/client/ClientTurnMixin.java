package cn.coostack.cooparticlesapi.mixin.events.client;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.client.ClientCalculatePlayerTurnEvent;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MouseHandler.class)
public class ClientTurnMixin {
    @ModifyExpressionValue(method = "turnPlayer", at = @At(value = "INVOKE", target = "Ljava/lang/Double;doubleValue()D", ordinal = 0, remap = false))
    private double coo$sensitivity(double value, @Share("cooSmooth") LocalBooleanRef smooth) {
        var event = CooEventBus.call(new ClientCalculatePlayerTurnEvent(value, Minecraft.getInstance().options.smoothCamera));
        smooth.set(event.getCinematicCameraEnabled());
        return event.getMouseSensitivity();
    }

    @ModifyExpressionValue(method = "turnPlayer", at = @At(value = "FIELD", target = "Lnet/minecraft/client/Options;smoothCamera:Z"))
    private boolean coo$smooth(boolean original, @Share("cooSmooth") LocalBooleanRef smooth) {
        return smooth.get();
    }
}
