package cn.coostack.cooparticlesapi.mixin.events.server;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.entity.player.StatAwardEvent;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.stats.Stat;
import net.minecraft.stats.StatsCounter;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(StatsCounter.class)
class StatsCounterMixin {
    @WrapMethod(method = "setValue")
    private void coo$setValue(Player player, Stat<?> stat, int value, Operation<Void> original) {
        var result = CooEventBus.call(new StatAwardEvent(player, stat, value));
        if (!result.isCancelled()) original.call(player, result.getStat(), result.getValue());
    }
}
