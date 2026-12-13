package cn.coostack.cooparticlesapi.mixin.events.world;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.block.NeighborNotifyEvent;
import cn.coostack.cooparticlesapi.event.events.world.server.ServerWorldSaveEvent;
import cn.coostack.cooparticlesapi.event.events.world.server.SleepFinishedTimeEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProgressListener;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.EnumSet;

/** 补充服务端存档、睡眠跳时和邻居通知回调。 */
@Mixin(ServerLevel.class)
abstract class ServerWorldHooksMixin {
    /** 原版跳过保存时不发布通知。 */
    @Inject(method = "save(Lnet/minecraft/util/ProgressListener;ZZ)V", at = @At("TAIL"))
    private void saved(ProgressListener listener, boolean flush, boolean skip, CallbackInfo ci) {
        if (!skip) CooEventBus.call(new ServerWorldSaveEvent((ServerLevel) (Object) this));
    }

    /** @return 监听器调整后的绝对昼夜时间，不影响常规时间推进。 */
    @ModifyArg(method = "tick(Ljava/util/function/BooleanSupplier;)V", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerLevel;setDayTime(J)V"), index = 0)
    private long wakeTime(long target) {
        return CooEventBus.call(new SleepFinishedTimeEvent((ServerLevel) (Object) this, target)).getNewTime();
    }

    @Inject(method = "updateNeighborsAt(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/Block;)V", at = @At("HEAD"), cancellable = true)
    private void notifyAllSides(BlockPos pos, Block source, CallbackInfo ci) {
        if (CooEventBus.call(new NeighborNotifyEvent((ServerLevel) (Object) this, pos, EnumSet.allOf(Direction.class), false)).isCancelled()) ci.cancel();
    }

    @Inject(method = "updateNeighborsAtExceptFromFacing(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/Block;Lnet/minecraft/core/Direction;)V", at = @At("HEAD"), cancellable = true)
    private void notifyExcept(BlockPos pos, Block source, Direction excluded, CallbackInfo ci) {
        EnumSet<Direction> sides = EnumSet.allOf(Direction.class);
        sides.remove(excluded);
        if (CooEventBus.call(new NeighborNotifyEvent((ServerLevel) (Object) this, pos, sides, false)).isCancelled()) ci.cancel();
    }
}
