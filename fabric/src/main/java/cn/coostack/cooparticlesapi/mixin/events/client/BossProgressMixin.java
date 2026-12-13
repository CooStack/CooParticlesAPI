package cn.coostack.cooparticlesapi.mixin.events.client;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.client.CustomizeGuiOverlayEvent.BossEventProgress;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.BossEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** 每条血条独立派发；保留原版循环及屏幕高度限制。 */
@Mixin(BossHealthOverlay.class)
public class BossProgressMixin {
    @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/BossHealthOverlay;drawBar(Lnet/minecraft/client/gui/GuiGraphics;IILnet/minecraft/world/BossEvent;)V"))
    private void cooparticlesapi$bar(BossHealthOverlay overlay, GuiGraphics graphics, int x, int y, BossEvent boss,
            Operation<Void> original, @Share("bossProgress") LocalRef<BossEventProgress> state) {
        var client = Minecraft.getInstance();
        var event = CooEventBus.call(new BossEventProgress(client.getWindow(), graphics, client.getTimer(),
                (LerpingBossEvent) boss, x, y, 10 + client.font.lineHeight));
        state.set(event);
        if (!event.isCancelled()) original.call(overlay, graphics, x, y, boss);
    }

    @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;III)I"))
    private int cooparticlesapi$title(GuiGraphics graphics, Font font, Component title, int x, int y, int color,
            Operation<Integer> original, @Share("bossProgress") LocalRef<BossEventProgress> state,
            @Local(index = 3) LocalIntRef row) {
        var event = state.get();
        row.set(event.getY() + event.getIncrement() - 19);
        return event.isCancelled() ? 0 : original.call(graphics, font, title, x, y, color);
    }
}
