package cn.coostack.cooparticlesapi.mixin.events.client;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.client.ClientEntityHighlightEvent;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public class ClientEntityHighlightMixin {
    @Inject(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/HitResult;getType()Lnet/minecraft/world/phys/HitResult$Type;", ordinal = 0))
    private void coo$entity(CallbackInfo ci, @Local(argsOnly = true) Camera camera, @Local(argsOnly = true) DeltaTracker delta,
                            @Local(index = 24) PoseStack pose, @Local(index = 25) MultiBufferSource.BufferSource source,
                            @Local(index = 26) HitResult hit) {
        if (hit instanceof EntityHitResult target) {
            CooEventBus.call(new ClientEntityHighlightEvent((LevelRenderer) (Object) this, camera, target, delta, pose, source));
        }
    }
}
