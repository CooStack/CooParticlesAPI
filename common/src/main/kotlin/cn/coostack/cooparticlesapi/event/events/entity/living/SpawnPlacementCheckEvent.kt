package cn.coostack.cooparticlesapi.event.events.entity.living

import cn.coostack.cooparticlesapi.event.api.CooEvent
import net.minecraft.core.BlockPos
import net.minecraft.util.RandomSource
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.MobSpawnType
import net.minecraft.world.level.ServerLevelAccessor

/**
 * 原版生成规则求值后触发，此时不要求存在实体实例。
 * @param entityType 待生成的实体类型
 * @param level 执行检查的服务端世界或生成区域
 * @param spawnType 生成原因
 * @param pos 候选生成位置
 * @param random 原版检查使用的随机源
 * @param defaultResult 原版规则结果
 * @param result 空值沿用原版，真强制通过，假强制拒绝，不跳过后续位置检查
 */
class SpawnPlacementCheckEvent(
    val entityType: EntityType<*>, val level: ServerLevelAccessor, val spawnType: MobSpawnType,
    val pos: BlockPos, val random: RandomSource, val defaultResult: Boolean, var result: Boolean? = null
) : CooEvent()
