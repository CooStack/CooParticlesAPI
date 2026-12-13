package cn.coostack.cooparticlesapi.mixin.events.world;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.block.NoteBlockEvent;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Cancellable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(NoteBlock.class)
class NoteBlockEventsMixin {
    @ModifyExpressionValue(method = "useWithoutItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;cycle(Lnet/minecraft/world/level/block/state/properties/Property;)Ljava/lang/Object;"))
    private Object change(Object cycled, BlockState state, Level world, BlockPos pos,
                          @Cancellable CallbackInfoReturnable<InteractionResult> callback) {
        BlockState next = (BlockState) cycled;
        var event = CooEventBus.call(new NoteBlockEvent.Change(world, pos, state, state.getValue(NoteBlock.NOTE),
                next.getValue(NoteBlock.NOTE)));
        if (event.isCancelled()) callback.setReturnValue(InteractionResult.FAIL);
        return next.setValue(NoteBlock.NOTE, event.getNoteId());
    }

    @WrapMethod(method = "triggerEvent")
    private boolean play(BlockState state, Level world, BlockPos pos, int type, int data, Operation<Boolean> original) {
        var event = CooEventBus.call(new NoteBlockEvent.Play(world, pos, state, state.getValue(NoteBlock.NOTE), state.getValue(NoteBlock.INSTRUMENT)));
        return !event.isCancelled() && original.call(state.setValue(NoteBlock.NOTE, event.getNoteId())
                .setValue(NoteBlock.INSTRUMENT, event.getInstrument()), world, pos, type, data);
    }
}
