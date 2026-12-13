package cn.coostack.cooparticlesapi.mixin.events.client;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.client.ClientAddAttributeTooltipsEvent;
import cn.coostack.cooparticlesapi.event.events.client.ClientGatherSkippedAttributeTooltipsEvent;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

@Mixin(ItemStack.class)
public class ClientAttributeTooltipsMixin {
    @Unique private static final ThreadLocal<ClientGatherSkippedAttributeTooltipsEvent> coo$attributeFilter = new ThreadLocal<>();

    @WrapOperation(method = "getTooltipLines", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;addAttributeTooltips(Ljava/util/function/Consumer;Lnet/minecraft/world/entity/player/Player;)V"))
    private void coo$attributes(ItemStack stack, Consumer<Component> tooltip, Player player, Operation<Void> original,
                                @Local(argsOnly = true) Item.TooltipContext context, @Local(argsOnly = true) TooltipFlag flag) {
        boolean visible = stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY).showInTooltip();
        var previous = coo$attributeFilter.get();
        try {
            if (visible) {
                coo$attributeFilter.set(CooEventBus.call(new ClientGatherSkippedAttributeTooltipsEvent(stack, context, player, flag, false)));
            } else {
                coo$attributeFilter.remove();
            }
            original.call(stack, tooltip, player);
        } finally {
            if (previous == null) coo$attributeFilter.remove();
            else coo$attributeFilter.set(previous);
        }
        CooEventBus.call(new ClientAddAttributeTooltipsEvent(stack, context, player, flag, visible)).getLines().forEach(tooltip);
    }

    @WrapOperation(method = "addAttributeTooltips", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;forEachModifier(Lnet/minecraft/world/entity/EquipmentSlotGroup;Ljava/util/function/BiConsumer;)V"))
    private void coo$filter(ItemStack stack, EquipmentSlotGroup group, BiConsumer<Holder<Attribute>, AttributeModifier> display,
                            Operation<Void> original) {
        var filter = coo$attributeFilter.get();
        if (filter == null || filter.getStack() != stack) {
            original.call(stack, group, display);
            return;
        }
        if (filter.getSkipAll() || filter.getSkippedGroups().contains(group)) return;
        BiConsumer<Holder<Attribute>, AttributeModifier> filtered = (attribute, modifier) -> {
            if (!filter.getSkippedIds().contains(modifier.id())) display.accept(attribute, modifier);
        };
        original.call(stack, group, filtered);
    }
}
