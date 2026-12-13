package cn.coostack.cooparticlesapi.mixin.events.client;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.client.RenderTooltipEvent;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.injection.At;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import java.util.Collections;
import java.util.List;
import java.util.ArrayList;
import java.util.Optional;
import com.mojang.datafixers.util.Either;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import org.spongepowered.asm.mixin.Shadow;

/** 物品入口保存上下文，所有提示只在最终布局入口派发一次。 */
@Mixin(GuiGraphics.class)
public abstract class TooltipLayoutMixin {
    @Shadow
    protected abstract void renderTooltipInternal(Font font, List<ClientTooltipComponent> components, int x, int y,
            ClientTooltipPositioner positioner);

    @WrapMethod(method = "renderComponentTooltip(Lnet/minecraft/client/gui/Font;Ljava/util/List;II)V")
    private void cooparticlesapi$text(Font font, List<Component> text, int x, int y, Operation<Void> original) {
        cooparticlesapi$collect(font, text, Optional.empty(), x, y);
    }

    @WrapMethod(method = "renderTooltip(Lnet/minecraft/client/gui/Font;Ljava/util/List;Ljava/util/Optional;II)V")
    private void cooparticlesapi$elements(Font font, List<Component> text, Optional<TooltipComponent> image,
            int x, int y, Operation<Void> original) {
        cooparticlesapi$collect(font, text, image, x, y);
    }

    @Unique
    private void cooparticlesapi$collect(Font font, List<Component> text, Optional<TooltipComponent> image, int x, int y) {
        var graphics = (GuiGraphics) (Object) this;
        var event = cooparticlesapi$gather(cooparticlesapi$stack, text, image, graphics.guiWidth(), graphics.guiHeight());
        if (event.isCancelled() || event.getTooltipElements().isEmpty()) return;
        int width = event.getTooltipElements().stream().mapToInt(line -> line.map(font::width, value -> 0)).max().orElse(0);
        int limit = width;
        if (x + width + 16 > event.getScreenWidth() && x - width - 16 < 4) {
            limit = x > event.getScreenWidth() / 2 ? x - 20 : event.getScreenWidth() - 16 - x;
        }
        if (event.getMaxWidth() > 0) limit = Math.min(limit, event.getMaxWidth());
        var components = new ArrayList<ClientTooltipComponent>();
        for (var element : event.getTooltipElements()) {
            if (element.right().isPresent()) {
                components.add(ClientTooltipComponent.create(element.right().get()));
            } else {
                var line = element.left().orElseThrow();
                if (limit < width) {
                    for (var part : font.split(line, Math.max(1, limit))) components.add(ClientTooltipComponent.create(part));
                } else {
                    components.add(ClientTooltipComponent.create(line instanceof Component component
                            ? component.getVisualOrderText() : Language.getInstance().getVisualOrder(line)));
                }
            }
        }
        renderTooltipInternal(font, components, x, y, DefaultTooltipPositioner.INSTANCE);
    }

    @Unique
    private static RenderTooltipEvent.GatherComponents cooparticlesapi$gather(ItemStack stack, List<Component> text,
            Optional<TooltipComponent> image, int width, int height) {
        var elements = new ArrayList<Either<FormattedText, TooltipComponent>>();
        for (var line : text) elements.add(Either.left(line));
        image.ifPresent(value -> elements.add(Math.min(1, elements.size()), Either.right(value)));
        return CooEventBus.call(new RenderTooltipEvent.GatherComponents(stack, width, height, elements, -1));
    }

    @Unique private ItemStack cooparticlesapi$stack = ItemStack.EMPTY;
    @Unique private RenderTooltipEvent.Pre cooparticlesapi$current;

    @WrapMethod(method = "renderTooltip(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;II)V")
    private void cooparticlesapi$item(Font font, ItemStack stack, int x, int y, Operation<Void> original) {
        var previous = cooparticlesapi$stack;
        cooparticlesapi$stack = stack;
        try {
            original.call(font, stack, x, y);
        } finally {
            cooparticlesapi$stack = previous;
        }
    }

    @WrapMethod(method = "renderTooltipInternal")
    private void cooparticlesapi$layout(Font font, List<ClientTooltipComponent> components, int x, int y,
            ClientTooltipPositioner positioner, Operation<Void> original) {
        if (components.isEmpty()) {
            original.call(font, components, x, y, positioner);
            return;
        }
        var graphics = (GuiGraphics) (Object) this;
        var event = new RenderTooltipEvent.Pre(cooparticlesapi$stack, graphics, x, y, graphics.guiWidth(),
                graphics.guiHeight(), font, Collections.unmodifiableList(components), positioner);
        var previous = cooparticlesapi$current;
        cooparticlesapi$current = event;
        try {
            cooparticlesapi$dispatch(event, components, original);
        } finally {
            cooparticlesapi$current = previous;
        }
    }

    @WrapOperation(method = "method_51743", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/tooltip/TooltipRenderUtil;renderTooltipBackground(Lnet/minecraft/client/gui/GuiGraphics;IIIII)V"))
    private void cooparticlesapi$background(GuiGraphics graphics, int x, int y, int width, int height, int z, Operation<Void> original) {
        var pre = cooparticlesapi$current;
        if (pre == null) {
            original.call(graphics, x, y, width, height, z);
            return;
        }
        var color = cooparticlesapi$color(pre, x, y);
        int top = color.getBackgroundStart(), bottom = color.getBackgroundEnd();
        int start = color.getBorderStart(), end = color.getBorderEnd();
        if (top == color.getOriginalBackgroundStart() && bottom == color.getOriginalBackgroundEnd()
                && start == color.getOriginalBorderStart() && end == color.getOriginalBorderEnd()) {
            original.call(graphics, x, y, width, height, z);
            return;
        }
        int left = x - 3, right = x + width + 3, upper = y - 3, lower = y + height + 3;
        graphics.fill(left, upper - 1, right, upper, z, top);
        graphics.fill(left, lower, right, lower + 1, z, bottom);
        graphics.fillGradient(left - 1, upper, right + 1, lower, z, top, bottom);
        graphics.fillGradient(left, upper + 1, left + 1, lower - 1, z, start, end);
        graphics.fillGradient(right - 1, upper + 1, right, lower - 1, z, start, end);
        graphics.fill(left, upper, right, upper + 1, z, start);
        graphics.fill(left, lower - 1, right, lower, z, end);
    }

    @Unique
    private static RenderTooltipEvent.Color cooparticlesapi$color(RenderTooltipEvent.Pre pre, int x, int y) {
        return CooEventBus.call(new RenderTooltipEvent.Color(pre.getItemStack(), pre.getGraphics(), x, y,
                pre.getFont(), pre.getComponents(), -267386864, -267386864, 1347420415, 1344798847));
    }

    @Unique
    private static void cooparticlesapi$dispatch(RenderTooltipEvent.Pre event, List<ClientTooltipComponent> components,
            Operation<Void> original) {
        if (!CooEventBus.call(event).isCancelled()) {
            original.call(event.getFont(), components, event.getX(), event.getY(), event.getTooltipPositioner());
        }
    }
}
