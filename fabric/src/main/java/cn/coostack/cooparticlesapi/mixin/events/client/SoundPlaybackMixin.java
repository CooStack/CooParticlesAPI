package cn.coostack.cooparticlesapi.mixin.events.client;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.client.ClientSoundPlayEvent;
import cn.coostack.cooparticlesapi.sound.SoundHandleContext;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.mojang.blaze3d.audio.Channel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundInstance;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.sounds.ChannelAccess;
import net.minecraft.client.sounds.SoundEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

/** 将请求和实际音源通知分开，避免尚未加载引擎时误发。 */
@Mixin(SoundEngine.class)
public class SoundPlaybackMixin {
    @WrapOperation(method = "play", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/resources/sounds/SoundInstance;canPlaySound()Z"))
    private boolean cooparticlesapi$play(SoundInstance requested, Operation<Boolean> original, @Local(argsOnly = true) LocalRef<SoundInstance> sound) {
        var engine = (SoundEngine) (Object) this;
        var result = cooparticlesapi$resolve(engine, requested);
        if (result == null) return false;
        sound.set(result);
        return original.call(result);
    }

    private static SoundInstance cooparticlesapi$resolve(SoundEngine engine, SoundInstance requested) {
        var event = CooEventBus.call(new ClientSoundPlayEvent(Minecraft.getInstance(), requested, engine));
        return event.isCancelled() ? null : event.getResult();
    }

    @Inject(method = "play", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/sounds/ChannelAccess$ChannelHandle;execute(Ljava/util/function/Consumer;)V"))
    private void cooparticlesapi$bind(SoundInstance sound, CallbackInfo ci, @Local ChannelAccess.ChannelHandle handle) {
        ((SoundHandleContext) handle).bindSound((SoundEngine) (Object) this, sound);
    }

    @ModifyArg(method = "method_19757",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/sounds/ChannelAccess$ChannelHandle;execute(Ljava/util/function/Consumer;)V"))
    private static Consumer<Channel> cooparticlesapi$source(Consumer<Channel> original,
            @Local(argsOnly = true) ChannelAccess.ChannelHandle handle) {
        return channel -> {
            original.accept(channel);
            ((SoundHandleContext) handle).sourceStarted(channel, false);
        };
    }

    @ModifyArg(method = "method_19758",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/sounds/ChannelAccess$ChannelHandle;execute(Ljava/util/function/Consumer;)V"))
    private static Consumer<Channel> cooparticlesapi$stream(Consumer<Channel> original,
            @Local(argsOnly = true) ChannelAccess.ChannelHandle handle) {
        return channel -> {
            original.accept(channel);
            ((SoundHandleContext) handle).sourceStarted(channel, true);
        };
    }
}
