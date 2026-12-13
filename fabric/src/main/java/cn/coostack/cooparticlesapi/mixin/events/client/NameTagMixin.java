package cn.coostack.cooparticlesapi.mixin.events.client;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.client.RenderNameTagEvent;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/** 共享变量只在本次绘制中存活，递归绘制不会覆盖外层名称。 */
@Mixin(EntityRenderer.class)
public class NameTagMixin {
    @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;shouldShowName(Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean cooparticlesapi$visible(EntityRenderer<?> renderer, Entity entity, Operation<Boolean> original,
            @Local(argsOnly = true, ordinal = 1) float delta, @Local(argsOnly = true) PoseStack poses,
            @Local(argsOnly = true) MultiBufferSource buffers, @Local(argsOnly = true) int light,
            @Share("cooparticlesapi$name") LocalRef<Component> content) {
        return cooparticlesapi$decide(new RenderNameTagEvent(entity, entity.getDisplayName(), renderer, poses, buffers, light, delta), original, content);
    }

    @Unique
    private static boolean cooparticlesapi$decide(RenderNameTagEvent event, Operation<Boolean> original, LocalRef<Component> content) {
        CooEventBus.call(event);
        content.set(event.getContent());
        return event.getCanRender() == null ? original.call(event.getEntityRenderer(), event.getEntity()) : event.getCanRender();
    }

    @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getDisplayName()Lnet/minecraft/network/chat/Component;"))
    private Component cooparticlesapi$content(Entity entity, Operation<Component> original,
            @Share("cooparticlesapi$name") LocalRef<Component> content) {
        return content.get() == null ? original.call(entity) : content.get();
    }
}
