package cn.coostack.cooparticlesapi.mixin.events.entity.player;

import cn.coostack.cooparticlesapi.listener.FabricAnvilEvents;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalFloatRef;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.BiConsumer;

/** 保留原版等级扣除、材料扣除及损坏判定，只替换本次预览或概率。 */
@Mixin(AnvilMenu.class)
abstract class AnvilMenuMixin extends ItemCombinerMenu {
    @Shadow private String itemName;
    @Shadow private int repairItemCountCost;
    @Shadow @Final private DataSlot cost;

    protected AnvilMenuMixin(MenuType<?> type, int id, Inventory inventory, ContainerLevelAccess access) {
        super(type, id, inventory, access);
    }

    @Inject(method = "createResult", at = @At("HEAD"), cancellable = true)
    private void preview(CallbackInfo ci) {
        var event = FabricAnvilEvents.preview(player, inputSlots.getItem(0), inputSlots.getItem(1), itemName);
        if (event == null) return;
        resultSlots.setItem(0, event.getOutput());
        cost.set((int) Math.clamp(event.getCost(), 0L, Integer.MAX_VALUE));
        repairItemCountCost = event.getMaterialCost();
        ci.cancel();
    }

    @Inject(method = "onTake", at = @At(value = "INVOKE", ordinal = 0,
            target = "Lnet/minecraft/world/Container;setItem(ILnet/minecraft/world/item/ItemStack;)V"))
    private void repair(Player actor, ItemStack output, CallbackInfo ci, @Share("breakChance") LocalFloatRef chance) {
        chance.set(FabricAnvilEvents.repair(actor, inputSlots.getItem(0), inputSlots.getItem(1), output));
    }

    @WrapOperation(method = "onTake", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/inventory/ContainerLevelAccess;execute(Ljava/util/function/BiConsumer;)V"))
    private void damage(ContainerLevelAccess access, BiConsumer<Level, BlockPos> action, Operation<Void> original,
                        @Share("breakChance") LocalFloatRef chance) {
        FabricAnvilEvents.withChance(chance.get(), () -> original.call(access, action));
    }

    @ModifyConstant(method = "method_24922", constant = @Constant(floatValue = 0.12F))
    private static float damageChance(float original) {
        return FabricAnvilEvents.chance(original);
    }
}
