package cn.coostack.cooparticlesapi;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.world.PlayLevelSoundEvent;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** 两个逻辑侧共用的世界音效回调，保持玩家筛选和随机种子不变。 */
public final class FabricLevelSounds {
    /** 只由世界层注入转发。 */
    private FabricLevelSounds() {}

    /** 固定位置播放前同步回写声音参数，取消或清空声音时不调用原方法。 */
    public static void atPosition(Level world, Player player, double x, double y, double z, Holder<SoundEvent> sound,
                                  SoundSource source, float volume, float pitch, long seed, Operation<Void> original) {
        var event = CooEventBus.call(new PlayLevelSoundEvent.AtPosition(world, new Vec3(x, y, z), sound, source, volume, pitch));
        if (!event.isCancelled() && event.getSound() != null) {
            original.call(player, x, y, z, event.getSound(), event.getSource(), event.getNewVolume(), event.getNewPitch(), seed);
        }
    }

    /** 保留绑定实体，不把跟随声音转换为静态位置。 */
    public static void atEntity(Player player, Entity entity, Holder<SoundEvent> sound, SoundSource source,
                                float volume, float pitch, long seed, Operation<Void> original) {
        var event = CooEventBus.call(new PlayLevelSoundEvent.AtEntity(entity, sound, source, volume, pitch));
        if (!event.isCancelled() && event.getSound() != null) {
            original.call(player, entity, event.getSound(), event.getSource(), event.getNewVolume(), event.getNewPitch(), seed);
        }
    }
}
