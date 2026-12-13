package cn.coostack.cooparticlesapi.mixin.events.client;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.client.ClientDetachedCameraDistanceEvent;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Camera.class)
public class ClientDetachedCameraMixin {
    @ModifyExpressionValue(method = "setup", at = @At(value = "CONSTANT", args = "floatValue=4.0"))
    private float coo$distance(float original, @Local(argsOnly = true, ordinal = 1) boolean flipped,
                               @Local(index = 6) float scale) {
        return CooEventBus.call(new ClientDetachedCameraDistanceEvent((Camera) (Object) this,
                flipped, scale, original)).getDistance();
    }
}
