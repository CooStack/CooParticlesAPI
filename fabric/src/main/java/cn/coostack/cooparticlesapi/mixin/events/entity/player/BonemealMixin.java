package cn.coostack.cooparticlesapi.mixin.events.entity.player;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.item.BonemealEvent;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BoneMealItem.class)
abstract class BonemealMixin {
    @Unique private static final ThreadLocal<Player> currentBonemealPlayer = new ThreadLocal<>();

    @WrapOperation(method = "useOn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/BoneMealItem;growCrop(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)Z"))
    private boolean supplyBonemealPlayer(ItemStack stack, Level level, BlockPos pos, Operation<Boolean> original, UseOnContext context) {
        Player previous = currentBonemealPlayer.get();
        currentBonemealPlayer.set(context.getPlayer());
        try {
            return original.call(stack, level, pos);
        } finally {
            if (previous == null) currentBonemealPlayer.remove();
            else currentBonemealPlayer.set(previous);
        }
    }

    @Inject(method = "growCrop", at = @At("HEAD"), cancellable = true)
    private static void checkBonemeal(ItemStack stack, Level level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        Player player = currentBonemealPlayer.get();
        currentBonemealPlayer.remove();
        if (player == null && level.isClientSide) return;
        BonemealEvent event = new BonemealEvent(player, level, pos, level.getBlockState(pos), stack);
        CooEventBus.call(event);
        if (event.isCancelled()) cir.setReturnValue(event.isSuccessful());
    }
}
