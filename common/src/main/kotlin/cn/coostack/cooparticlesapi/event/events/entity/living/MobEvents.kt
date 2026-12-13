package cn.coostack.cooparticlesapi.event.events.entity.living

import net.minecraft.world.entity.AgeableMob
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.MobSpawnType
import net.minecraft.world.entity.TamableAnimal
import net.minecraft.world.entity.animal.Animal
import net.minecraft.world.entity.player.Player

/** mob 尝试把攻击目标从 previous 改为 target，空值表示没有目标。 */
class LivingChangeTargetEvent(val mob: Mob, val previous: LivingEntity?, val target: LivingEntity?) :
    LivingAttemptEvent(mob)

/** mob 进入原版消失检查，取消仅跳过本次检查，不设置永久保留标志。 */
class MobDespawnEvent(val mob: Mob) : LivingAttemptEvent(mob)

/** mob 进入基础生成初始化，reason 为生成原因，此时尚不能保证入世成功。 */
class MobFinalizeSpawnEvent(val mob: Mob, val reason: MobSpawnType) : LivingActionEvent(mob)

/** mob 尝试转换为 type，keepEquipment 表示是否保留装备。 */
class LivingConversionPreEvent(val mob: Mob, val type: EntityType<*>, val keepEquipment: Boolean) :
    LivingAttemptEvent(mob)

/** mob 转换成功，outcome 为返回的新生物。 */
class LivingConversionPostEvent(val mob: Mob, val outcome: Mob) : LivingActionEvent(mob)

/** animal 尝试进入繁殖状态，player 为可空的喂食玩家。 */
class AnimalInLoveEvent(val animal: Animal, val player: Player?) : LivingAttemptEvent(animal)

/** animal 尝试与 partner 繁殖，取消会跳过本次生成方法，不重置双方繁殖状态。 */
class AnimalBreedEvent(val animal: Animal, val partner: Animal) : LivingAttemptEvent(animal)

/** animal 与 partner 进入繁殖结算，child 为可空幼体，尚未保证幼体已加入世界。 */
class BabyEntitySpawnEvent(val animal: Animal, val partner: Animal, val child: AgeableMob?) :
    LivingActionEvent(animal)

/** animal 被 player 驯服后的通知，不代表调用者后续反馈已完成。 */
class AnimalTameEvent(val animal: TamableAnimal, val player: Player) : LivingActionEvent(animal)
