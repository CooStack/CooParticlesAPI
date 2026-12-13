package cn.coostack.cooparticlesapi.mixin.events.entity.living;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.entity.living.LivingDropsEvent;
import cn.coostack.cooparticlesapi.listener.DeathDropCapture;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import java.util.ArrayList;
import java.util.List;

/** 每个实体独立收集，仅在原版死亡结算执行期间暂缓物品入世。 */
@Mixin(LivingEntity.class)
abstract class LivingDropsMixin implements DeathDropCapture {
    @Shadow protected int lastHurtByPlayerTime;
    @Unique private List<ItemEntity> pendingDeathItems;

    @Override
    public boolean captureDeathItem(ItemEntity item) {
        return pendingDeathItems != null && pendingDeathItems.add(item);
    }

    @WrapMethod(method = "dropAllDeathLoot(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;)V")
    private void collectDeathItems(ServerLevel level, DamageSource source, Operation<Void> original) {
        List<ItemEntity> outer = pendingDeathItems;
        List<ItemEntity> items = new ArrayList<>();
        pendingDeathItems = items;
        try {
            original.call(level, source);
        } finally {
            pendingDeathItems = outer;
        }
        var event = CooEventBus.call(new LivingDropsEvent((LivingEntity) (Object) this, source, items, lastHurtByPlayerTime > 0));
        if (!event.isCancelled()) {
            for (ItemEntity item : items) level.addFreshEntity(item);
        }
    }
}
