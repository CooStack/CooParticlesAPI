package cn.coostack.cooparticlesapi.mixin.events.entity.player;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.entity.player.PlayerItemPickupPostEvent;
import cn.coostack.cooparticlesapi.event.events.entity.player.PlayerItemPickupPreEvent;
import cn.coostack.cooparticlesapi.event.events.item.ItemExpireEvent;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** 仅拦截背包接受物品与自然消失路径，不拦截空物品清理。 */
@Mixin(ItemEntity.class)
abstract class PlayerDroppedItemMixin {
    @Shadow private int age;

    @WrapOperation(method = "playerTouch", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Inventory;add(Lnet/minecraft/world/item/ItemStack;)Z"))
    private boolean pickup(Inventory inventory, ItemStack stack, Operation<Boolean> original, Player player) {
        ItemEntity item = (ItemEntity) (Object) this;
        if (CooEventBus.call(new PlayerItemPickupPreEvent(player, item)).isCancelled()) return false;
        ItemStack before = stack.copy();
        boolean accepted = original.call(inventory, stack);
        if (accepted) CooEventBus.call(new PlayerItemPickupPostEvent(player, item, before));
        return accepted;
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", ordinal = 1,
            target = "Lnet/minecraft/world/entity/item/ItemEntity;discard()V"))
    private void expire(ItemEntity item, Operation<Void> original) {
        int extra = CooEventBus.call(new ItemExpireEvent(item, 0)).getExtraLife();
        if (extra > 0) age -= Math.min(extra, age - Short.MIN_VALUE - 1);
        else original.call(item);
    }
}
