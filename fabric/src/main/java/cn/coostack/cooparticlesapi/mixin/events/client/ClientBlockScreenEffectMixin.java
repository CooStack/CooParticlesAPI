package cn.coostack.cooparticlesapi.mixin.events.client;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.client.ClientRenderBlockScreenEffectEvent;
import cn.coostack.cooparticlesapi.event.events.client.ClientRenderBlockScreenEffectEvent.OverlayType;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ScreenEffectRenderer.class)
public class ClientBlockScreenEffectMixin {
    @Unique private static final ThreadLocal<PoseStack> coo$overlayPose = new ThreadLocal<>();

    @WrapOperation(method = "renderScreenEffect", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ScreenEffectRenderer;getViewBlockingState(Lnet/minecraft/world/entity/player/Player;)Lnet/minecraft/world/level/block/state/BlockState;"))
    private static BlockState coo$sample(Player player, Operation<BlockState> sample, @Local(argsOnly = true) PoseStack pose) {
        PoseStack previous = coo$overlayPose.get();
        coo$overlayPose.set(pose);
        try {
            return sample.call(player);
        } finally {
            if (previous == null) coo$overlayPose.remove();
            else coo$overlayPose.set(previous);
        }
    }

    @ModifyReturnValue(method = "getViewBlockingState", at = @At(value = "RETURN", ordinal = 0))
    private static BlockState coo$block(BlockState block, Player player, @Local(index = 1) BlockPos.MutableBlockPos pos) {
        PoseStack pose = coo$overlayPose.get();
        if (pose == null || block == null) return block;
        var event = new ClientRenderBlockScreenEffectEvent(player, pose, OverlayType.BLOCK, block, pos.immutable());
        return CooEventBus.call(event).isCancelled() ? null : block;
    }

    @WrapWithCondition(method = "renderScreenEffect", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ScreenEffectRenderer;renderWater(Lnet/minecraft/client/Minecraft;Lcom/mojang/blaze3d/vertex/PoseStack;)V"))
    private static boolean coo$water(Minecraft client, PoseStack pose) {
        return !CooEventBus.call(new ClientRenderBlockScreenEffectEvent(client.player, pose, OverlayType.WATER,
                Blocks.WATER.defaultBlockState(), client.player.blockPosition())).isCancelled();
    }

    @WrapWithCondition(method = "renderScreenEffect", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ScreenEffectRenderer;renderFire(Lnet/minecraft/client/Minecraft;Lcom/mojang/blaze3d/vertex/PoseStack;)V"))
    private static boolean coo$fire(Minecraft client, PoseStack pose) {
        return !CooEventBus.call(new ClientRenderBlockScreenEffectEvent(client.player, pose, OverlayType.FIRE,
                Blocks.FIRE.defaultBlockState(), client.player.blockPosition())).isCancelled();
    }
}
