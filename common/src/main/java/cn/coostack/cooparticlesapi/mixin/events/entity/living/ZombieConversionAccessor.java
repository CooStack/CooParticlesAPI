package cn.coostack.cooparticlesapi.mixin.events.entity.living;

import net.minecraft.world.entity.monster.Zombie;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** 僵尸和尸壳共用溺水转化倒计时。 */
@Mixin(Zombie.class)
public interface ZombieConversionAccessor {
    @Accessor("conversionTime") void setWaterConversionTime(int ticks);
}
