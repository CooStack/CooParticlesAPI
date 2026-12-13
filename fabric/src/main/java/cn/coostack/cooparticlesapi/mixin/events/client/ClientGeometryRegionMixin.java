package cn.coostack.cooparticlesapi.mixin.events.client;

import cn.coostack.cooparticlesapi.event.events.client.ClientAddSectionGeometryEvent.Renderer;
import cn.coostack.cooparticlesapi.event.client.SectionGeometryCarrier;
import net.minecraft.client.renderer.chunk.RenderChunkRegion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import java.util.List;

@Mixin(RenderChunkRegion.class)
public class ClientGeometryRegionMixin implements SectionGeometryCarrier {
    @Unique private List<Renderer> coo$geometry = List.of();

    @Override
    public void setSectionGeometry(List<Renderer> renderers) {
        coo$geometry = List.copyOf(renderers);
    }

    @Override
    public List<Renderer> getSectionGeometry() {
        return coo$geometry;
    }
}
