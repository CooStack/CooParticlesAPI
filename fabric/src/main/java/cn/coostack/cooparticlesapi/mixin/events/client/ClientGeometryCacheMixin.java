package cn.coostack.cooparticlesapi.mixin.events.client;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.client.SectionGeometryCarrier;
import cn.coostack.cooparticlesapi.event.events.client.ClientAddSectionGeometryEvent;
import cn.coostack.cooparticlesapi.event.events.client.ClientAddSectionGeometryEvent.Renderer;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.client.renderer.chunk.RenderChunkRegion;
import net.minecraft.client.renderer.chunk.RenderRegionCache;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(RenderRegionCache.class)
public class ClientGeometryCacheMixin {
    @ModifyExpressionValue(method = "createRegion", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/chunk/LevelChunk;isSectionEmpty(I)Z"))
    private boolean coo$collect(boolean empty, @Local(argsOnly = true) Level level, @Local(argsOnly = true) SectionPos section,
                                @Share("cooGeometry") LocalRef<List<Renderer>> renderers) {
        var event = CooEventBus.call(new ClientAddSectionGeometryEvent(section.origin(), level));
        renderers.set(event.getRenderers());
        return empty && event.getRenderers().isEmpty();
    }

    @Inject(method = "createRegion", at = @At("RETURN"))
    private void coo$assign(CallbackInfoReturnable<RenderChunkRegion> ci, @Share("cooGeometry") LocalRef<List<Renderer>> renderers) {
        if (ci.getReturnValue() instanceof SectionGeometryCarrier region && renderers.get() != null) {
            region.setSectionGeometry(renderers.get());
        }
    }
}
