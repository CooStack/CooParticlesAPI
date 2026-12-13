package cn.coostack.cooparticlesapi.mixin.events.entity.player;

import cn.coostack.cooparticlesapi.listener.EnchantmentQueries;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** 只替换游戏查询值，不拦截物品组件、合成或附魔写入。 */
@Mixin(EnchantmentHelper.class)
abstract class EnchantmentQueryMixin {
    @ModifyReturnValue(method = "getItemEnchantmentLevel", at = @At("RETURN"))
    private static int single(int original, Holder<Enchantment> target, ItemStack stack) {
        var levels = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        levels.set(target, original);
        EnchantmentQueries.publish(stack, levels, target);
        return levels.getLevel(target);
    }

    @ModifyExpressionValue(method = "runIterationOnItem(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/enchantment/EnchantmentHelper$EnchantmentVisitor;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getOrDefault(Lnet/minecraft/core/component/DataComponentType;Ljava/lang/Object;)Ljava/lang/Object;"))
    private static Object all(Object original, ItemStack stack) {
        var levels = new ItemEnchantments.Mutable((ItemEnchantments) original);
        EnchantmentQueries.publish(stack, levels, null);
        return levels.toImmutable();
    }
}
