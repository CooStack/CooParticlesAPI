package cn.coostack.cooparticlesapi.mixin.events.entity.player;

import cn.coostack.cooparticlesapi.listener.FabricGrindstoneEvents;
import cn.coostack.cooparticlesapi.listener.GrindstonePreview;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.GrindstoneMenu;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 只保留当前预览的经验覆盖值。 */
@Mixin(GrindstoneMenu.class)
abstract class GrindstoneMenuMixin implements GrindstonePreview {
    @Shadow @Final private Container resultSlots;
    @Shadow @Final Container repairSlots;
    @Unique private int previewExperience = -1;

    public Container inputs() { return repairSlots; }
    public int previewXp() { return previewExperience; }

    @Inject(method = "createResult", at = @At("HEAD"), cancellable = true)
    private void preview(CallbackInfo ci) {
        var event = FabricGrindstoneEvents.preview(repairSlots.getItem(0), repairSlots.getItem(1));
        previewExperience = event == null ? -1 : event.getXp();
        if (event == null) return;
        resultSlots.setItem(0, event.getOutput());
        ci.cancel();
    }
}
