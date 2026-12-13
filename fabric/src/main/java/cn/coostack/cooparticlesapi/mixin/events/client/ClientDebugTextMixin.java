package cn.coostack.cooparticlesapi.mixin.events.client;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.client.ClientDebugTextEvent;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import com.llamalad7.mixinextras.injector.WrapWithCondition;

import java.util.List;

@Mixin(DebugScreenOverlay.class)
public abstract class ClientDebugTextMixin {
    @Shadow protected abstract List<String> getSystemInformation();

    @WrapOperation(method = "drawGameInformation", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/DebugScreenOverlay;renderLines(Lnet/minecraft/client/gui/GuiGraphics;Ljava/util/List;Z)V"))
    private void coo$bothColumns(DebugScreenOverlay overlay, GuiGraphics graphics, List<String> left, boolean alignLeft, Operation<Void> draw) {
        Minecraft client = Minecraft.getInstance();
        List<String> right = getSystemInformation();
        CooEventBus.call(new ClientDebugTextEvent(client.getWindow(), graphics, client.getTimer(), left, right));
        draw.call(overlay, graphics, left, alignLeft);
        draw.call(overlay, graphics, right, false);
    }

    @WrapWithCondition(method = "method_51746", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/DebugScreenOverlay;drawSystemInformation(Lnet/minecraft/client/gui/GuiGraphics;)V"))
    private boolean coo$skipSecondDraw(DebugScreenOverlay overlay, GuiGraphics graphics) {
        return false;
    }
}
