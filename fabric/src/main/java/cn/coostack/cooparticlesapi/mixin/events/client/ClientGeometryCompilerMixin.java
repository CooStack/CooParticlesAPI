package cn.coostack.cooparticlesapi.mixin.events.client;

import cn.coostack.cooparticlesapi.event.client.SectionGeometryCarrier;
import cn.coostack.cooparticlesapi.event.events.client.ClientAddSectionGeometryEvent;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SectionBufferBuilderPack;
import net.minecraft.client.renderer.chunk.RenderChunkRegion;
import net.minecraft.client.renderer.chunk.SectionCompiler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;

@Mixin(SectionCompiler.class)
public abstract class ClientGeometryCompilerMixin {
    @Shadow protected abstract BufferBuilder getOrBeginLayer(Map<RenderType, BufferBuilder> layers, SectionBufferBuilderPack pack, RenderType type);

    @Inject(method = "compile", at = @At(value = "INVOKE", target = "Ljava/util/Map;entrySet()Ljava/util/Set;", remap = false))
    private void coo$geometry(CallbackInfoReturnable<SectionCompiler.Results> ci, @Local(argsOnly = true) RenderChunkRegion region,
                              @Local(argsOnly = true) SectionBufferBuilderPack pack, @Local(index = 9) PoseStack pose,
                              @Local(index = 10) Map<RenderType, BufferBuilder> layers) {
        var renderers = ((SectionGeometryCarrier) region).getSectionGeometry();
        if (renderers.isEmpty()) return;
        var context = new ClientAddSectionGeometryEvent.Context(region, pose, type -> getOrBeginLayer(layers, pack, type));
        for (var renderer : renderers) renderer.render(context);
    }
}
