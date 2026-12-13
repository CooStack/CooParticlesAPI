package cn.coostack.cooparticlesapi.event.events.world

import cn.coostack.cooparticlesapi.event.api.CooEvent
import cn.coostack.cooparticlesapi.event.api.EventCancelable
import net.minecraft.core.Holder
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3

/**
 * [world] 广播或筛选本地玩家之前的播放请求，监听此父类可同时接收两种来源。
 * [sound] 置空或取消均阻止本次播放。[source] 为混音分类，[originalVolume] 和 [originalPitch]
 * 是请求的原始音量和音高倍率。只在调用线程修改，例如 `event.newVolume *= 0.5F`。
 */
sealed class PlayLevelSoundEvent(
    val world: Level, var sound: Holder<SoundEvent>?, var source: SoundSource,
    val originalVolume: Float, val originalPitch: Float
) : CooEvent(), EventCancelable {
    /** 后续广播或本地播放使用的音量。 */
    var newVolume = originalVolume

    /** 后续广播或本地播放使用的音高倍率。 */
    var newPitch = originalPitch

    /** 是否停止本次世界播放请求。 */
    override var isCancelled = false

    /** [world] 中固定位置 [position] 的 [sound]，沿用请求的 [source]、[volume] 和 [pitch]。 */
    class AtPosition(world: Level, val position: Vec3, sound: Holder<SoundEvent>?, source: SoundSource, volume: Float, pitch: Float) :
        PlayLevelSoundEvent(world, sound, source, volume, pitch)

    /** 跟随 [entity] 播放的 [sound]，沿用请求的 [source]、[volume] 和 [pitch]。 */
    class AtEntity(val entity: Entity, sound: Holder<SoundEvent>?, source: SoundSource, volume: Float, pitch: Float) :
        PlayLevelSoundEvent(entity.level(), sound, source, volume, pitch)
}
