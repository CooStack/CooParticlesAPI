package cn.coostack.cooparticlesapi.mixin.events.entity.living;

import net.minecraft.world.entity.monster.Skeleton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** 骷髅冻结转化倒计时。 */
@Mixin(Skeleton.class)
public interface SkeletonConversionAccessor {
    @Accessor("conversionTime") void setFreezeConversionTime(int ticks);
}
