package cn.coostack.cooparticlesapi.mixin.events.entity;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.entity.EntityEnteringSectionEvent;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalLongRef;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.EntityAccess;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.world.level.entity.TransientEntitySectionManager$Callback")
abstract class TransientSectionMixin {
    @Shadow private long currentSectionKey;
    @Shadow @Final private EntityAccess entity;

    @Inject(method = "onMove", at = @At("HEAD"))
    private void beforeSectionMove(CallbackInfo ci, @Share("priorSection") LocalLongRef prior) {
        prior.set(currentSectionKey);
    }

    @Inject(method = "onMove", at = @At("RETURN"))
    private void afterSectionMove(CallbackInfo ci, @Share("priorSection") LocalLongRef prior) {
        if (entity instanceof Entity moved && prior.get() != currentSectionKey) {
            CooEventBus.call(new EntityEnteringSectionEvent(moved, prior.get(), currentSectionKey));
        }
    }
}
