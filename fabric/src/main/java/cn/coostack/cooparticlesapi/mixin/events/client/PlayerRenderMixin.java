package cn.coostack.cooparticlesapi.mixin.events.client;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.client.RenderPlayerEvent;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/** 只包围具体玩家重载，不重复处理泛型桥接方法。 */
@Mixin(PlayerRenderer.class)
public class PlayerRenderMixin {
    @WrapMethod(method = "render(Lnet/minecraft/client/player/AbstractClientPlayer;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V")
    private void cooparticlesapi$render(AbstractClientPlayer player, float yaw, float delta, PoseStack poses,
            MultiBufferSource buffers, int light, Operation<Void> original) {
        cooparticlesapi$dispatch((PlayerRenderer) (Object) this, player, yaw, delta, poses, buffers, light, original);
    }

    @Unique
    private static void cooparticlesapi$dispatch(PlayerRenderer renderer, AbstractClientPlayer player, float yaw,
            float delta, PoseStack poses, MultiBufferSource buffers, int light, Operation<Void> original) {
        if (CooEventBus.call(new RenderPlayerEvent.Pre(player, renderer, delta, poses, buffers, light)).isCancelled()) return;
        original.call(player, yaw, delta, poses, buffers, light);
        CooEventBus.call(new RenderPlayerEvent.Post(player, renderer, delta, poses, buffers, light));
    }
}
