package cn.coostack.cooparticlesapi.mixin.events.world;

import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.block.SculkCatalystBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** 幽匿催发体的经验字段与矿石的中间映射不同。 */
@Mixin(SculkCatalystBlock.class)
public interface CatalystExperienceAccessor {
    /** @return 幽匿催发体的经验分布，使用当前世界随机源采样。 */
    @Accessor("xpRange")
    IntProvider getCatalystExperienceRange();
}
