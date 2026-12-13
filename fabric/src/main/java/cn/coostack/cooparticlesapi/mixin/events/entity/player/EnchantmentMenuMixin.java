package cn.coostack.cooparticlesapi.mixin.events.entity.player;

import cn.coostack.cooparticlesapi.listener.EnchantmentQueries;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.List;

/** 第一轮逐行计算结束时修改要求，第二轮生成附魔提示前生效。 */
@Mixin(EnchantmentMenu.class)
abstract class EnchantmentMenuMixin {
    @Shadow @Final public int[] costs;

    @Inject(method = "method_17411", at = @At(value = "FIELD", target = "Lnet/minecraft/world/inventory/EnchantmentMenu;costs:[I", ordinal = 3))
    private void level(ItemStack item, Level world, BlockPos pos, CallbackInfo ci,
                       @Local(index = 5) int power, @Local(index = 6) int row) {
        costs[row] = EnchantmentQueries.level(world, pos, row, power, item, costs[row], costs[row]);
    }

    @Inject(method = "method_17410", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;consume(ILnet/minecraft/world/entity/LivingEntity;)V"))
    private void applied(ItemStack original, int row, Player player, int cost, ItemStack lapis, Level level, BlockPos pos,
                         CallbackInfo ci, @Local(index = 8) ItemStack result, @Local(index = 9) List<EnchantmentInstance> enchantments) {
        EnchantmentQueries.applied(player, result, enchantments);
    }
}
