package cn.coostack.cooparticlesapi.mixin.events.entity.player;

import cn.coostack.cooparticlesapi.listener.FabricGrindstoneEvents;
import cn.coostack.cooparticlesapi.listener.GrindstonePreview;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 结果已取走；在菜单的世界访问器内完成一次结算。 */
@Mixin(targets = "net.minecraft.world.inventory.GrindstoneMenu$4")
abstract class GrindstoneTakeMixin {
    @Shadow @Final GrindstoneMenu field_16780;
    @Shadow @Final ContainerLevelAccess val$access;
    @Shadow protected abstract int getExperienceAmount(Level level);

    @Inject(method = "onTake", at = @At("HEAD"), cancellable = true)
    private void take(Player player, ItemStack stack, CallbackInfo ci) {
        GrindstonePreview menu = (GrindstonePreview) field_16780;
        val$access.execute((level, pos) -> {
            var inputs = menu.inputs();
            int xp = menu.previewXp() < 0 ? getExperienceAmount(level) : menu.previewXp();
            var event = FabricGrindstoneEvents.take(inputs.getItem(0), inputs.getItem(1), xp);
            if (event == null) return;
            if (level instanceof ServerLevel server) ExperienceOrb.award(server, Vec3.atCenterOf(pos), Math.max(0, event.getXp()));
            level.levelEvent(1042, pos, 0);
            inputs.setItem(0, event.getNewTopItem());
            inputs.setItem(1, event.getNewBottomItem());
            inputs.setChanged();
        });
        ci.cancel();
    }
}
