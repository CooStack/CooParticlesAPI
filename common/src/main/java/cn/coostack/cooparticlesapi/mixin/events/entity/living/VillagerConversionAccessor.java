package cn.coostack.cooparticlesapi.mixin.events.entity.living;

import net.minecraft.world.entity.monster.ZombieVillager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** 村民治疗倒计时，不改动治疗者。 */
@Mixin(ZombieVillager.class)
public interface VillagerConversionAccessor {
    @Accessor("villagerConversionTime") void setCureConversionTime(int ticks);
}
