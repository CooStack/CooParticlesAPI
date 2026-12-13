package cn.coostack.cooparticlesapi.mixin.events.entity.living;

import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** 猪灵的主世界停留时间递增。 */
@Mixin(AbstractPiglin.class)
public interface PiglinConversionAccessor {
    @Accessor("timeInOverworld") void setPiglinConversionTime(int ticks);
}
