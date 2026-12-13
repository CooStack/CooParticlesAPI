package cn.coostack.cooparticlesapi.mixin.events.client;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.client.RenderGuiLayerEvent;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** 仅包装原版构造器中的单层注册，不包装条件分组，保留原版深度推进。 */
@Mixin(Gui.class)
public class GuiLayerMixin {
    @Unique private int cooparticlesapi$layerIndex;

    @ModifyArg(method = "<init>", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/LayeredDraw;add(Lnet/minecraft/client/gui/LayeredDraw$Layer;)Lnet/minecraft/client/gui/LayeredDraw;"),
            index = 0, require = 15, allow = 15)
    private LayeredDraw.Layer cooparticlesapi$namedLayer(LayeredDraw.Layer layer) {
        // 1.21.1 先构造两个条件组，再将睡眠层插入它们之间。
        String path = switch (cooparticlesapi$layerIndex++) {
            case 0 -> "camera_overlays";
            case 1 -> "crosshair";
            case 2 -> "cooparticlesapi:hotbar_and_decorations";
            case 3 -> "experience_level";
            case 4 -> "effects";
            case 5 -> "boss_overlay";
            case 6 -> "demo_overlay";
            case 7 -> "debug_overlay";
            case 8 -> "scoreboard_sidebar";
            case 9 -> "overlay_message";
            case 10 -> "title";
            case 11 -> "chat";
            case 12 -> "tab_list";
            case 13 -> "subtitle_overlay";
            case 14 -> "sleep_overlay";
            default -> throw new IllegalStateException("未知的原版 HUD 层");
        };
        var name = ResourceLocation.parse(path);
        return (graphics, delta) -> {
            if (CooEventBus.call(new RenderGuiLayerEvent.Pre(graphics, delta, name, layer)).isCancelled()) return;
            layer.render(graphics, delta);
            CooEventBus.call(new RenderGuiLayerEvent.Post(graphics, delta, name, layer));
        };
    }
}
