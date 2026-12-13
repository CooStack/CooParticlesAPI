package cn.coostack.cooparticlesapi.mixin.events.world;

import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.block.DropExperienceBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** 在破坏回调之前读取矿石经验分布。 */
@Mixin(DropExperienceBlock.class)
public interface DropExperienceAccessor {
    /** @return 方块原有的经验分布，调用者使用当前世界随机源采样。 */
    @Accessor("xpRange")
    IntProvider getDropExperienceRange();
}
