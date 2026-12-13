package cn.coostack.cooparticlesapi.event.events.entity.living

import net.minecraft.world.entity.AgeableMob
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.MobSpawnType
import net.minecraft.world.entity.SpawnGroupData
import net.minecraft.world.DifficultyInstance
import net.minecraft.world.level.ServerLevelAccessor
import cn.coostack.cooparticlesapi.event.api.EventCancelable
import net.minecraft.world.entity.TamableAnimal
import net.minecraft.world.entity.animal.Animal
import net.minecraft.world.entity.player.Player

/** mob 尝试把攻击目标从 previous 改为 target，空值表示没有目标。 */
class LivingChangeTargetEvent(val mob: Mob, val previous: LivingEntity?, val target: LivingEntity?) :
    LivingAttemptEvent(mob)

/** mob 进入原版消失检查，取消仅跳过本次检查，不设置永久保留标志。 */
class MobDespawnEvent(val mob: Mob) : LivingAttemptEvent(mob) {
    /** 空值沿用原版，真强制消失，假阻止消失。旧监听器的取消操作等同于拒绝。 */
    var result: Boolean? = null
        get() = if (isCancelled) false else field
        set(value) {
            field = value?.takeIf { it }
            isCancelled = value == false
        }
}

/** 自然生成计数后、检查群体上限前触发。修改 [size] 不影响 [mob] 自身的其他群体限制。 */
class SpawnClusterSizeEvent(val mob: Mob, var size: Int) : LivingActionEvent(mob)

/** 服务端 [parent] 分裂时同步修改待入世的 [children]，取消仅阻止子实体生成，不保留父实体。 */
class MobSplitEvent(val parent: Mob, val children: MutableList<Mob>) : LivingAttemptEvent(parent)

/** [mob] 因 [reason] 即将初始化。[level] 和 [difficulty] 仅旧构造器可能不提供；[spawnData] 是本组共享数据。 */
class MobFinalizeSpawnEvent @JvmOverloads constructor(
    val mob: Mob, val reason: MobSpawnType, val level: ServerLevelAccessor? = null,
    var difficulty: DifficultyInstance? = null, var spawnData: SpawnGroupData? = null
) : LivingActionEvent(mob), EventCancelable {
    /** 跳过初始化，仍可入世。 */
    override var isCancelled = false

    /** 阻止入世，独立于初始化。 */
    var isSpawnCancelled = false
}

/** mob 尝试转换为 type，keepEquipment 表示是否保留装备。 */
class LivingConversionPreEvent(val mob: Mob, val type: EntityType<*>, val keepEquipment: Boolean) :
    LivingAttemptEvent(mob) {
    /** 请求写入原版计时字段，不自动取消转化。递增计时的生物可设为零重新累计。 */
    var conversionTimer: Int? = null
}

/** mob 转换成功，outcome 为返回的新生物。 */
class LivingConversionPostEvent(val mob: Mob, val outcome: Mob) : LivingActionEvent(mob)

/** animal 尝试进入繁殖状态，player 为可空的喂食玩家。 */
class AnimalInLoveEvent(val animal: Animal, val player: Player?) : LivingAttemptEvent(animal)

/** animal 尝试与 partner 繁殖，取消会跳过本次生成方法，不重置双方繁殖状态。 */
class AnimalBreedEvent(val animal: Animal, val partner: Animal) : LivingAttemptEvent(animal)

/** 原版成功判定后、实际驯服前，取消走失败反馈。 */
class AnimalTamePreEvent(val animal: Animal, val player: Player) : LivingAttemptEvent(animal)

/** 在繁殖结算前替换幼体；狐狸只接受狐狸幼体。 */
class BabyEntitySpawnPreEvent(val animal: Animal, val partner: Animal, var child: AgeableMob?) : LivingAttemptEvent(animal)

/** animal 与 partner 进入繁殖结算，child 为可空幼体，尚未保证幼体已加入世界。 */
class BabyEntitySpawnEvent(val animal: Animal, val partner: Animal, val child: AgeableMob?) :
    LivingActionEvent(animal)

/** animal 被 player 驯服后的通知，不代表调用者后续反馈已完成。 */
class AnimalTameEvent(val animal: TamableAnimal, val player: Player) : LivingActionEvent(animal)
