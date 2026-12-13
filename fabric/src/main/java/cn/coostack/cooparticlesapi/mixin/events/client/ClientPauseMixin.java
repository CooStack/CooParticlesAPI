package cn.coostack.cooparticlesapi.mixin.events.client;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.client.ClientPauseChangeEvent;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Minecraft;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Minecraft.class)
public class ClientPauseMixin {
    @WrapOperation(method = "runTick", at = @At(value = "FIELD", target = "Lnet/minecraft/client/Minecraft;pause:Z", opcode = Opcodes.PUTFIELD))
    private void coo$pause(Minecraft client, boolean next, Operation<Void> write) {
        if (next == client.isPaused() || CooEventBus.call(new ClientPauseChangeEvent.Pre(next)).isCancelled()) return;
        write.call(client, next);
        CooEventBus.call(new ClientPauseChangeEvent.Post(next));
    }
}
