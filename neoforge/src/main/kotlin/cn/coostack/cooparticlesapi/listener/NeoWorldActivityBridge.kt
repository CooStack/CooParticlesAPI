package cn.coostack.cooparticlesapi.listener

import cn.coostack.cooparticlesapi.event.CooEventBus
import cn.coostack.cooparticlesapi.event.events.block.BlockGrowFeatureEvent
import cn.coostack.cooparticlesapi.event.events.world.PotentialSpawnsEvent
import net.minecraft.server.level.ServerLevel
import net.neoforged.neoforge.event.level.BlockGrowFeatureEvent as NativeGrow
import net.neoforged.neoforge.event.level.LevelEvent
import cn.coostack.cooparticlesapi.event.events.block.CreateFluidSourceEvent
import cn.coostack.cooparticlesapi.event.events.block.CropGrowEvent
import cn.coostack.cooparticlesapi.event.events.block.FluidPlaceBlockEvent
import cn.coostack.cooparticlesapi.event.events.block.NoteBlockEvent
import cn.coostack.cooparticlesapi.event.events.block.PortalSpawnEvent
import cn.coostack.cooparticlesapi.event.events.world.ExplosionKnockbackEvent
import cn.coostack.cooparticlesapi.event.events.world.ModifyCustomSpawnersEvent
import cn.coostack.cooparticlesapi.event.events.world.VillageSiegeEvent
import net.minecraft.world.level.Level
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.event.level.BlockEvent
import net.neoforged.neoforge.event.level.ExplosionKnockbackEvent as NativeKnockback
import net.neoforged.neoforge.event.level.ModifyCustomSpawnersEvent as NativeSpawners
import net.neoforged.neoforge.event.level.NoteBlockEvent as NativeNote
import net.neoforged.neoforge.event.level.block.CreateFluidSourceEvent as NativeSource
import net.neoforged.neoforge.event.level.block.CropGrowEvent as NativeCrop
import net.neoforged.neoforge.event.village.VillageSiegeEvent as NativeSiege

/** 在原生事件的当前线程分发，并将监听器的修改写回原对象。 */
@EventBusSubscriber
object NeoWorldActivityBridge {
    @JvmStatic @SubscribeEvent
    fun grow(event: NativeGrow) {
        val result = CooEventBus.call(BlockGrowFeatureEvent(event.level, event.random, event.pos, event.feature))
        event.setFeature(result.feature)
        if (result.isCancelled) event.isCanceled = true
    }

    @JvmStatic @SubscribeEvent
    fun candidates(event: LevelEvent.PotentialSpawns) {
        val world = event.level as? ServerLevel ?: return
        val before = event.spawnerDataList
        val result = CooEventBus.call(PotentialSpawnsEvent(world, event.mobCategory, event.pos, before.toMutableList()))
        if (result.isCancelled) event.isCanceled = true
        else if (result.candidates != before) {
            before.toList().forEach { event.removeSpawnerData(it) }
            result.candidates.forEach { event.addSpawnerData(it) }
        }
    }

    @JvmStatic @SubscribeEvent
    fun change(event: NativeNote.Change) {
        val old = event.oldOctave.ordinal * 12 + event.oldNote.ordinal
        val result = CooEventBus.call(NoteBlockEvent.Change(event.level as Level, event.pos, event.state, old, event.vanillaNoteId))
        if (result.isCancelled) event.isCanceled = true else event.applyNote(result.noteId)
    }

    @JvmStatic @SubscribeEvent
    fun play(event: NativeNote.Play) {
        val result = CooEventBus.call(NoteBlockEvent.Play(event.level as Level, event.pos, event.state, event.vanillaNoteId, event.instrument))
        if (result.isCancelled) {
            event.isCanceled = true
            return
        }
        event.applyNote(result.noteId)
        event.instrument = result.instrument
    }

    private fun NativeNote.applyNote(id: Int) {
        setNote(NativeNote.Note.entries[id % 12], NativeNote.Octave.entries[id / 12])
    }

    @JvmStatic @SubscribeEvent
    fun portal(event: BlockEvent.PortalSpawnEvent) {
        val world = event.level as? Level ?: return
        if (CooEventBus.call(PortalSpawnEvent(world, event.pos, event.state, event.portalSize)).isCancelled) event.isCanceled = true
    }

    @JvmStatic @SubscribeEvent
    fun place(event: BlockEvent.FluidPlaceBlockEvent) {
        val result = CooEventBus.call(FluidPlaceBlockEvent(event.level, event.pos, event.liquidPos, event.originalState, event.newState))
        event.newState = result.resultingState
        if (result.isCancelled) event.isCanceled = true
    }

    @JvmStatic @SubscribeEvent
    fun source(event: NativeSource) {
        val request = CreateFluidSourceEvent(event.level, event.pos, event.state, event.vanillaResult)
        request.canConvert = event.canConvert()
        event.setCanConvert(CooEventBus.call(request).canConvert)
    }

    @JvmStatic @SubscribeEvent
    fun pre(event: NativeCrop.Pre) {
        val request = CropGrowEvent.Pre(event.level as Level, event.pos, event.state)
        request.result = when (event.result) {
            NativeCrop.Pre.Result.GROW -> true
            NativeCrop.Pre.Result.DO_NOT_GROW -> false
            else -> null
        }
        event.result = when (CooEventBus.call(request).result) {
            true -> NativeCrop.Pre.Result.GROW
            false -> NativeCrop.Pre.Result.DO_NOT_GROW
            null -> NativeCrop.Pre.Result.DEFAULT
        }
    }

    @JvmStatic @SubscribeEvent
    fun post(event: NativeCrop.Post) {
        CooEventBus.call(CropGrowEvent.Post(event.level as Level, event.pos, event.originalState, event.state))
    }

    @JvmStatic @SubscribeEvent
    fun knockback(event: NativeKnockback) {
        event.knockbackVelocity = CooEventBus.call(ExplosionKnockbackEvent(event.level, event.explosion,
            event.affectedEntity, event.knockbackVelocity)).knockbackVelocity
    }

    @JvmStatic @SubscribeEvent
    fun spawners(event: NativeSpawners) {
        CooEventBus.call(ModifyCustomSpawnersEvent(event.level, event.customSpawners))
    }

    @JvmStatic @SubscribeEvent
    fun siege(event: NativeSiege) {
        if (CooEventBus.call(VillageSiegeEvent(event.siege, event.level, event.player, event.attemptedSpawnPos)).isCancelled) {
            event.isCanceled = true
        }
    }
}
