package cn.coostack.cooparticlesapi.event.client;

import cn.coostack.cooparticlesapi.event.events.client.ClientAddSectionGeometryEvent.Renderer;

import java.util.List;

/** 跟随区段快照传递绘制列表，不将世界对象放入全局缓存。 */
public interface SectionGeometryCarrier {
    void setSectionGeometry(List<Renderer> renderers);

    List<Renderer> getSectionGeometry();
}
