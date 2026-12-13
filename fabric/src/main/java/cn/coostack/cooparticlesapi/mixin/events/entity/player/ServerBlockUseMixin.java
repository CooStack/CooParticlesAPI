package cn.coostack.cooparticlesapi.mixin.events.entity.player;

import cn.coostack.cooparticlesapi.event.events.entity.player.PlayerUseBlockEvent;
import cn.coostack.cooparticlesapi.listener.StructureInteractionEvents;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 每次方法调用单独保留决策；不改变旁观检查和方块已消费时的提前返回。 */
@Mixin(ServerPlayerGameMode.class)
abstract class ServerBlockUseMixin {
    @Inject(method = "useItemOn", at = @At("HEAD"), cancellable = true)
    private void beforeUse(ServerPlayer player, Level level, ItemStack stack, InteractionHand hand, BlockHitResult hit,
                           CallbackInfoReturnable<InteractionResult> cir, @Share("blockUse") LocalRef<PlayerUseBlockEvent> ref) {
        var event = StructureInteractionEvents.block(player, hand, hit);
        ref.set(event);
        if (event.getResult() != InteractionResult.PASS) cir.setReturnValue(event.getResult());
    }

    @ModifyVariable(method = "useItemOn", at = @At("STORE"), ordinal = 1)
    private boolean skipBlock(boolean skip, @Share("blockUse") LocalRef<PlayerUseBlockEvent> ref) {
        return StructureInteractionEvents.skip(ref.get().getUseBlock(), skip);
    }

    @ModifyExpressionValue(method = "useItemOn", at = {
            @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;isEmpty()Z", ordinal = 2),
            @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemCooldowns;isOnCooldown(Lnet/minecraft/world/item/Item;)Z")})
    private boolean skipItem(boolean skip, @Share("blockUse") LocalRef<PlayerUseBlockEvent> ref) {
        return StructureInteractionEvents.skip(ref.get().getUseItem(), skip);
    }
}
