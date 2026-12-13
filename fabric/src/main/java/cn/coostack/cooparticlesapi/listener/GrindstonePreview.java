package cn.coostack.cooparticlesapi.listener;

import net.minecraft.world.Container;

/** 输出槽读取当前菜单的预览，不在玩家之间共享状态。 */
public interface GrindstonePreview {
    Container inputs();
    int previewXp();
}
