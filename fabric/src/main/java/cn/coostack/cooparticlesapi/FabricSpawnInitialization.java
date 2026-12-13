package cn.coostack.cooparticlesapi;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.entity.living.MobFinalizeSpawnEvent;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.ServerLevelAccessor;
import java.util.IdentityHashMap;

/** 区块生成可能并行，仅抑制当前线程已接管实体的基类通知。 */
public final class FabricSpawnInitialization {
    /** 按实例身份记录嵌套调用，避免新实体复用相同编号。 */
    private static final ThreadLocal<IdentityHashMap<Mob, Boolean>> active = new ThreadLocal<>();

    /** 仅由生成注入调用。 */
    private FabricSpawnInitialization() {}

    /** 未接管的路径保留原来的基类通知。 */
    public static void notifyBase(Mob mob, ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason, SpawnGroupData data) {
        var current = active.get();
        if (current == null || !current.containsKey(mob)) {
            CooEventBus.call(new MobFinalizeSpawnEvent(mob, reason, level, difficulty, data));
        }
    }

    /** 自定义 NBT 不执行初始化，但仍保留入世判定。 */
    public static void customSpawner(Mob mob, ServerLevelAccessor level, DifficultyInstance difficulty, LocalBooleanRef deny) {
        var event = new MobFinalizeSpawnEvent(mob, MobSpawnType.SPAWNER, level, difficulty, null);
        deny.set(CooEventBus.call(event).isSpawnCancelled());
    }

    /** @return 初始化结果；跳过初始化时为空。 */
    public static SpawnGroupData initialize(Mob mob, ServerLevelAccessor level, DifficultyInstance difficulty,
            MobSpawnType reason, SpawnGroupData data, Operation<SpawnGroupData> original, LocalBooleanRef deny) {
        var current = active.get();
        if (current == null) {
            current = new IdentityHashMap<>();
            active.set(current);
        }
        boolean nested = current.put(mob, true) != null;
        try {
            var event = CooEventBus.call(new MobFinalizeSpawnEvent(mob, reason, level, difficulty, data));
            deny.set(event.isSpawnCancelled());
            if (event.isCancelled()) return null;
            return original.call(mob, level, event.getDifficulty() == null ? difficulty : event.getDifficulty(), reason, event.getSpawnData());
        } finally {
            if (!nested) current.remove(mob);
            if (current.isEmpty()) active.remove();
        }
    }
}
