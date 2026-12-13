package cn.coostack.cooparticlesapi.mixin.events.server;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.item.PotionBrewEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BrewingStandBlockEntity.class)
abstract class PotionBrewMixin {
    @Inject(method = "doBrew", at = @At("HEAD"), cancellable = true)
    private static void coo$attempt(Level level, BlockPos pos, NonNullList<ItemStack> inventory, CallbackInfo info) {
        var copy = NonNullList.withSize(inventory.size(), ItemStack.EMPTY);
        for (int i = 0; i < inventory.size(); i++) copy.set(i, inventory.get(i).copy());
        if (!CooEventBus.call(new PotionBrewEvent.Pre(copy)).isCancelled()) return;
        // 与 21.1.200 的 EventHooks.onPotionAttemptBrew 保持一致，有任意槽位匹配才通知后置事件。
        boolean matched = false;
        for (int i = 0; i < inventory.size(); i++) {
            matched |= ItemStack.matches(copy.get(i), inventory.get(i));
            inventory.set(i, copy.get(i));
        }
        if (matched) CooEventBus.call(new PotionBrewEvent.Post(inventory));
        info.cancel();
    }

    @Inject(method = "doBrew", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;shrink(I)V"))
    private static void coo$brewed(Level level, BlockPos pos, NonNullList<ItemStack> inventory, CallbackInfo info) {
        CooEventBus.call(new PotionBrewEvent.Post(inventory));
    }
}
