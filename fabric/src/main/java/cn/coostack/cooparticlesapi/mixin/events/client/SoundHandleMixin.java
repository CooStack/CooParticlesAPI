package cn.coostack.cooparticlesapi.mixin.events.client;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.client.ClientSoundSourceEvent;
import cn.coostack.cooparticlesapi.sound.SoundHandleContext;
import com.mojang.blaze3d.audio.Channel;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.ChannelAccess;
import net.minecraft.client.sounds.SoundEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/** 每次声道分配都有独立句柄，异步完成时无需读游戏线程的音效映射。 */
@Mixin(ChannelAccess.ChannelHandle.class)
public class SoundHandleMixin implements SoundHandleContext {
    @Unique private SoundInstance cooparticlesapi$sound;
    @Unique private SoundEngine cooparticlesapi$engine;

    @Override
    public void bindSound(SoundEngine engine, SoundInstance sound) {
        cooparticlesapi$engine = engine;
        cooparticlesapi$sound = sound;
    }

    @Override
    public void sourceStarted(Channel channel, boolean streaming) {
        if (streaming) {
            CooEventBus.call(new ClientSoundSourceEvent.Streaming(cooparticlesapi$engine, cooparticlesapi$sound, channel));
        } else {
            CooEventBus.call(new ClientSoundSourceEvent.Static(cooparticlesapi$engine, cooparticlesapi$sound, channel));
        }
    }
}
