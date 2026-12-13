package cn.coostack.cooparticlesapi.listener;

import net.minecraft.world.entity.item.ItemEntity;

/** 生物在死亡结算期间接收自身生成的物品。 */
public interface DeathDropCapture {
    /**
     * @param item 原版准备生成的物品实体
     * @return 是否已收集并应跳过立即生成
     */
    boolean captureDeathItem(ItemEntity item);
}
