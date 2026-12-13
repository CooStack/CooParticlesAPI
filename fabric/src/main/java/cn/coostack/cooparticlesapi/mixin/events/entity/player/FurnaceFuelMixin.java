package cn.coostack.cooparticlesapi.mixin.events.entity.player;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.item.FurnaceFuelBurnTimeEvent;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractFurnaceBlockEntity.class)
abstract class FurnaceFuelMixin {
    @Unique private RecipeType<?> fuelRecipeType;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void rememberFuelRecipe(BlockEntityType<?> type, BlockPos pos, BlockState state, RecipeType<?> recipeType, CallbackInfo ci) {
        fuelRecipeType = recipeType;
    }

    @ModifyReturnValue(method = "getBurnDuration", at = @At("RETURN"))
    private int changeBurnTime(int initial, ItemStack stack) {
        if (stack.isEmpty()) return initial;
        FurnaceFuelBurnTimeEvent event = new FurnaceFuelBurnTimeEvent(stack, initial, fuelRecipeType);
        CooEventBus.call(event);
        return event.getBurnTime();
    }

    @ModifyReturnValue(method = "isFuel", at = @At("RETURN"))
    private static boolean canBurn(boolean initial, ItemStack stack) {
        if (stack.isEmpty()) return initial;
        int duration = AbstractFurnaceBlockEntity.getFuel().getOrDefault(stack.getItem(), initial ? 1 : 0);
        FurnaceFuelBurnTimeEvent event = new FurnaceFuelBurnTimeEvent(stack, duration, null);
        CooEventBus.call(event);
        return event.getBurnTime() > 0;
    }
}
