package cn.coostack.cooparticlesapi.mixin.events.entity.living;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.entity.living.LivingGetProjectileEvent;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({LivingEntity.class, Monster.class, Player.class})
abstract class LivingProjectileMixin {
    @ModifyReturnValue(method = "getProjectile", at = @At("RETURN"))
    private ItemStack chooseProjectile(ItemStack original, ItemStack item) {
        LivingEntity living = (LivingEntity) (Object) this;
        if (living instanceof Player && !(item.getItem() instanceof ProjectileWeaponItem)) return original;
        return CooEventBus.call(new LivingGetProjectileEvent(living, item, original)).getProjectileItemStack();
    }
}
