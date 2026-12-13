package cn.coostack.cooparticlesapi.mixin.events.client;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.client.ClientSelectMusicEvent;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.MusicManager;
import net.minecraft.sounds.Music;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MusicManager.class)
public abstract class ClientMusicSelectionMixin {
    @Shadow private SoundInstance currentMusic;
    @Shadow private int nextSongDelay;
    @Shadow public abstract void stopPlaying();

    @Inject(method = "tick", at = @At(value = "FIELD", target = "Lnet/minecraft/client/sounds/MusicManager;currentMusic:Lnet/minecraft/client/resources/sounds/SoundInstance;", ordinal = 0), cancellable = true)
    private void coo$select(CallbackInfo callback, @Local LocalRef<Music> choice) {
        Music music = CooEventBus.call(new ClientSelectMusicEvent(choice.get(), currentMusic, choice.get())).getMusic();
        choice.set(music);
        if (music == null) {
            if (currentMusic != null) stopPlaying();
            nextSongDelay = 0;
            callback.cancel();
        }
    }
}
