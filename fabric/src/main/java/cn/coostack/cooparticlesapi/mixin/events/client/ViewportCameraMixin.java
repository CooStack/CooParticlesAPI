package cn.coostack.cooparticlesapi.mixin.events.client;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.client.ClientViewportEvent;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** 在计算相机方向向量前写入横滚，镜像视角反转横滚，睡眠视角清零。 */
@Mixin(Camera.class)
public class ViewportCameraMixin {
    @Unique private float cooparticlesapi$roll;

    @WrapOperation(method = "setup", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setRotation(FF)V", ordinal = 0))
    private void cooparticlesapi$angles(Camera camera, float yaw, float pitch, Operation<Void> original,
            @Local(argsOnly = true) float partialTick) {
        var event = CooEventBus.call(new ClientViewportEvent.ComputeCameraAngles(Minecraft.getInstance(), camera, partialTick, yaw, pitch, 0F));
        cooparticlesapi$roll = event.getRoll();
        original.call(camera, event.getYaw(), event.getPitch());
    }

    @WrapOperation(method = "setup", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setRotation(FF)V", ordinal = 1))
    private void cooparticlesapi$reverse(Camera camera, float yaw, float pitch, Operation<Void> original) {
        cooparticlesapi$roll = -cooparticlesapi$roll;
        original.call(camera, yaw, pitch);
    }

    @WrapOperation(method = "setup", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setRotation(FF)V", ordinal = 2))
    private void cooparticlesapi$sleep(Camera camera, float yaw, float pitch, Operation<Void> original) {
        cooparticlesapi$roll = 0F;
        original.call(camera, yaw, pitch);
    }

    @ModifyArg(method = "setRotation(FF)V", at = @At(value = "INVOKE", target = "Lorg/joml/Quaternionf;rotationYXZ(FFF)Lorg/joml/Quaternionf;", remap = false), index = 2)
    private float cooparticlesapi$rollRadians(float original) {
        return original - (float) Math.toRadians(cooparticlesapi$roll);
    }
}
