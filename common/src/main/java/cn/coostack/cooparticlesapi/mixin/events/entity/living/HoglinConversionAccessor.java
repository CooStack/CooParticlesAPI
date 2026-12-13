package cn.coostack.cooparticlesapi.mixin.events.entity.living;

import net.minecraft.world.entity.monster.hoglin.Hoglin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** 疣猪兽的主世界停留时间递增。 */
@Mixin(Hoglin.class)
public interface HoglinConversionAccessor {
    @Accessor("timeInOverworld") void setHoglinConversionTime(int ticks);
}
