package cn.coostack.cooparticlesapi.mixin.events.world;

import cn.coostack.cooparticlesapi.FabricLevelSounds;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;

/** 客户端只接入世界层，不重复派发声音引擎事件。 */
@Mixin(ClientLevel.class)
abstract class ClientLevelSoundMixin {
    @WrapMethod(method = "playSeededSound(Lnet/minecraft/world/entity/player/Player;DDDLnet/minecraft/core/Holder;Lnet/minecraft/sounds/SoundSource;FFJ)V")
    private void atPosition(Player player, double x, double y, double z, Holder<SoundEvent> sound,
                            SoundSource source, float volume, float pitch, long seed, Operation<Void> original) {
        FabricLevelSounds.atPosition((Level) (Object) this, player, x, y, z, sound, source, volume, pitch, seed, original);
    }

    @WrapMethod(method = "playSeededSound(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/core/Holder;Lnet/minecraft/sounds/SoundSource;FFJ)V")
    private void atEntity(Player player, Entity entity, Holder<SoundEvent> sound, SoundSource source,
                          float volume, float pitch, long seed, Operation<Void> original) {
        FabricLevelSounds.atEntity(player, entity, sound, source, volume, pitch, seed, original);
    }
}
