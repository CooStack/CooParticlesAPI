package cn.coostack.cooparticlesapi.mixin.events.client;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.client.ClientSoundPlayEvent;
import cn.coostack.cooparticlesapi.event.events.client.ClientSoundReloadPostEvent;
import cn.coostack.cooparticlesapi.event.events.client.ClientSoundReloadPreEvent;
import cn.coostack.cooparticlesapi.event.events.client.ClientSoundStopEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 将 SoundEngine 的客户端回调同步派发到公共事件总线。 */
@Mixin(SoundEngine.class)
public abstract class SoundEngineEventsMixin {
    /** 音效播放请求处理前，不保证最终可听。取消将跳过本次原版处理。 */
    @Inject(method = "play(Lnet/minecraft/client/resources/sounds/SoundInstance;)V", at = @At("HEAD"), cancellable = true)
    private void cooparticlesapi$ClientSoundPlayEvent(SoundInstance sound, CallbackInfo ci) {
        if (CooEventBus.call(new ClientSoundPlayEvent(Minecraft.getInstance(), sound)).isCancelled()) {
            ci.cancel();
        }
    }

    /** 请求停止单个音效时。 */
    @Inject(method = "stop(Lnet/minecraft/client/resources/sounds/SoundInstance;)V", at = @At("HEAD"))
    private void cooparticlesapi$ClientSoundStopEvent(SoundInstance sound, CallbackInfo ci) {
        CooEventBus.call(new ClientSoundStopEvent(Minecraft.getInstance(), sound));
    }

    /** 音效引擎重载前。 */
    @Inject(method = "reload()V", at = @At("HEAD"))
    private void cooparticlesapi$ClientSoundReloadPreEvent(CallbackInfo ci) {
        CooEventBus.call(new ClientSoundReloadPreEvent(Minecraft.getInstance()));
    }

    /** 音效引擎重载正常返回后。 */
    @Inject(method = "reload()V", at = @At("RETURN"))
    private void cooparticlesapi$ClientSoundReloadPostEvent(CallbackInfo ci) {
        CooEventBus.call(new ClientSoundReloadPostEvent(Minecraft.getInstance()));
    }
}
