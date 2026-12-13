package cn.coostack.cooparticlesapi.mixin.events.server;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.entity.player.ItemStackedOnOtherEvent;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerMenu.class)
abstract class StackedItemMixin {
    @Shadow private SlotAccess createCarriedSlotAccess() { throw new AssertionError(); }

    @Inject(method = "tryItemClickBehaviourOverride", at = @At("HEAD"), cancellable = true)
    private void coo$stacked(Player player, ClickAction action, Slot slot, ItemStack target, ItemStack carried,
                             CallbackInfoReturnable<Boolean> callback) {
        var event = new ItemStackedOnOtherEvent(player, carried, target, slot, action, createCarriedSlotAccess());
        if (CooEventBus.call(event).isCancelled()) callback.setReturnValue(true);
    }
}
