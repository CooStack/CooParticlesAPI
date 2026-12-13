package cn.coostack.cooparticlesapi.mixin.events.entity.player;

import cn.coostack.cooparticlesapi.listener.FishingLoot;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.player.ItemFishedEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.List;

/** 只关联当前事件与收竿列表，不重复发布事件。 */
@Mixin(value = ItemFishedEvent.class, remap = false)
abstract class FishingLootMixin implements FishingLoot {
    @Unique private List<ItemStack> caughtLoot;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void capture(List<ItemStack> stacks, int damage, FishingHook hook, CallbackInfo ci) {
        caughtLoot = stacks;
    }

    public List<ItemStack> fishingLoot() { return caughtLoot; }
}
