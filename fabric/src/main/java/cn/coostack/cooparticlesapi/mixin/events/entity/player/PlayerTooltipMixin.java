package cn.coostack.cooparticlesapi.mixin.events.entity.player;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.item.ItemTooltipEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

/** 最终提示行可编辑，跳过隐藏提示的提前返回。 */
@Mixin(ItemStack.class)
abstract class PlayerTooltipMixin {
    @Inject(method = "getTooltipLines", at = @At("TAIL"), cancellable = true)
    private void tooltip(Item.TooltipContext context, Player player, TooltipFlag flags, CallbackInfoReturnable<List<Component>> cir) {
        var lines = new ArrayList<>(cir.getReturnValue());
        CooEventBus.call(new ItemTooltipEvent(player, (ItemStack) (Object) this, context, flags, lines));
        cir.setReturnValue(lines);
    }
}
