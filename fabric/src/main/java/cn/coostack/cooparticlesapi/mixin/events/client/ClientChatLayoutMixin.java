package cn.coostack.cooparticlesapi.mixin.events.client;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.client.ClientChatLayoutEvent;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ChatComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Gui.class)
public class ClientChatLayoutMixin {
    @WrapOperation(method = "renderChat", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ChatComponent;render(Lnet/minecraft/client/gui/GuiGraphics;IIIZ)V"))
    private void coo$layout(ChatComponent chat, GuiGraphics graphics, int tick, int mouseX, int mouseY, boolean focused,
                            Operation<Void> render, @Local(argsOnly = true) DeltaTracker tracker) {
        int bottom = graphics.guiHeight() - 40;
        var event = CooEventBus.call(new ClientChatLayoutEvent(Minecraft.getInstance().getWindow(), graphics, tracker, 0, bottom));
        graphics.pose().pushPose();
        try {
            graphics.pose().translate(event.getPosX(), (event.getPosY() - bottom) / chat.getScale(), 0.0);
            render.call(chat, graphics, tick, mouseX, mouseY, focused);
        } finally {
            graphics.pose().popPose();
        }
    }
}
