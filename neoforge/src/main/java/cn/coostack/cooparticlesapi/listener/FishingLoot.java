package cn.coostack.cooparticlesapi.listener;

import net.minecraft.world.item.ItemStack;
import java.util.List;

/** 原生事件公开的是副本，这里保留构造时实际收竿列表。 */
public interface FishingLoot {
    List<ItemStack> fishingLoot();
}
