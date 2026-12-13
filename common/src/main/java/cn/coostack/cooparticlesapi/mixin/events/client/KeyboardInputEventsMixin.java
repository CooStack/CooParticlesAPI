package cn.coostack.cooparticlesapi.mixin.events.client;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.client.ClientMovementInputEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.KeyboardInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 将 KeyboardInput 的客户端回调同步派发到公共事件总线。 */
@Mixin(KeyboardInput.class)
public abstract class KeyboardInputEventsMixin {
    /** 键盘移动输入更新后，可调整输入状态。 */
    @Inject(method = "tick(ZF)V", at = @At("RETURN"))
    private void cooparticlesapi$ClientMovementInputEvent(boolean slow, float factor, CallbackInfo ci) {
        CooEventBus.call(new ClientMovementInputEvent(Minecraft.getInstance(), (KeyboardInput)(Object) this, slow, factor));
    }
}
