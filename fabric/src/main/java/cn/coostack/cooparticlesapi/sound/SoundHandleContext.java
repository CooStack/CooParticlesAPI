package cn.coostack.cooparticlesapi.sound;

import com.mojang.blaze3d.audio.Channel;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;

/** 跨异步缓冲加载传递本次播放上下文。 */
public interface SoundHandleContext {
    /** @param engine 播放引擎
     * @param sound 替换后的声音 */
    void bindSound(SoundEngine engine, SoundInstance sound);

    /** @param channel 实际音源
     * @param streaming 是否为流式缓冲 */
    void sourceStarted(Channel channel, boolean streaming);
}
