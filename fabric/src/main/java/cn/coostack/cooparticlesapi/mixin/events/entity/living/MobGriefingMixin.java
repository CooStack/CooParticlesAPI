package cn.coostack.cooparticlesapi.mixin.events.entity.living;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.entity.living.EntityMobGriefingEvent;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.SnowGolem;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.level.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({Mob.class, SnowGolem.class, Ravager.class})
abstract class MobGriefingMixin {
    @WrapOperation(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/GameRules;getBoolean(Lnet/minecraft/world/level/GameRules$Key;)Z"))
    private boolean checkMobGriefing(GameRules rules, GameRules.Key<GameRules.BooleanValue> key, Operation<Boolean> original) {
        boolean value = original.call(rules, key);
        if (key != GameRules.RULE_MOBGRIEFING) return value;
        return CooEventBus.call(new EntityMobGriefingEvent((Mob) (Object) this, value, value)).getCanGrief();
    }
}
