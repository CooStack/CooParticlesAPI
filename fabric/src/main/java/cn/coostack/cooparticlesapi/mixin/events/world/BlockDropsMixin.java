package cn.coostack.cooparticlesapi.mixin.events.world;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.block.BlockDropsEvent;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RedStoneOreBlock;
import net.minecraft.world.level.block.SculkSensorBlock;
import net.minecraft.world.level.block.SculkShriekerBlock;
import net.minecraft.world.level.block.SpawnerBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import org.spongepowered.asm.mixin.injection.At;

/** 仅在原版遍历掉落列表期间接管物品入场，监听器执行前已经恢复外层捕获。 */
@Mixin(Block.class)
abstract class BlockDropsMixin {
    /** 线程隔离的当前物品收集目标，作用域结束后恢复或移除。 */
    @Unique private static final ThreadLocal<List<ItemEntity>> cooDropTarget = new ThreadLocal<>();

    /** 保留原版经验掉落规则。 */
    @Shadow protected abstract void popExperience(ServerLevel world, BlockPos pos, int amount);

    /** 保留原版物品位置、速度、拾取延迟及游戏规则检查。 */
    @WrapOperation(method = "dropResources", at = @At(value = "INVOKE", target = "Ljava/util/List;forEach(Ljava/util/function/Consumer;)V"), require = 3)
    private static void captureDrops(List<ItemStack> items, Consumer<ItemStack> consumer, Operation<Void> original,
                                     @Share("cooDrops") LocalRef<List<ItemEntity>> result) {
        List<ItemEntity> previous = cooDropTarget.get();
        List<ItemEntity> drops = new ArrayList<>();
        result.set(drops);
        cooDropTarget.set(drops);
        try {
            original.call(items, consumer);
        } finally {
            if (previous == null) cooDropTarget.remove();
            else cooDropTarget.set(previous);
        }
    }

    /** @return 收集期间的入列结果，或独立物品生成的原版结果。 */
    @WrapOperation(method = "popResource(Lnet/minecraft/world/level/Level;Ljava/util/function/Supplier;Lnet/minecraft/world/item/ItemStack;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
    private static boolean collectDrop(Level level, Entity entity, Operation<Boolean> original) {
        List<ItemEntity> drops = cooDropTarget.get();
        if (drops != null && entity instanceof ItemEntity item) return drops.add(item);
        return original.call(level, entity);
    }

    @WrapOperation(method = "dropResources(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;spawnAfterBreak(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/item/ItemStack;Z)V"))
    private static void ordinaryDrops(BlockState state, ServerLevel world, BlockPos pos, ItemStack tool, boolean xp,
                                      Operation<Void> original, @Share("cooDrops") LocalRef<List<ItemEntity>> drops) {
        finishDrops(state, world, pos, tool, original, drops.get(), null, null);
    }

    @WrapOperation(method = "dropResources(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;spawnAfterBreak(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/item/ItemStack;Z)V"))
    private static void tileDrops(BlockState state, ServerLevel world, BlockPos pos, ItemStack tool, boolean xp,
                                  Operation<Void> original, BlockState source, LevelAccessor level, BlockPos location,
                                  BlockEntity tile, @Share("cooDrops") LocalRef<List<ItemEntity>> drops) {
        finishDrops(state, world, pos, tool, original, drops.get(), tile, null);
    }

    @WrapOperation(method = "dropResources(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemStack;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;spawnAfterBreak(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/item/ItemStack;Z)V"))
    private static void toolDrops(BlockState state, ServerLevel world, BlockPos pos, ItemStack tool, boolean xp,
                                  Operation<Void> original, BlockState source, Level level, BlockPos location,
                                  BlockEntity tile, Entity breaker, ItemStack used, @Share("cooDrops") LocalRef<List<ItemEntity>> drops) {
        finishDrops(state, world, pos, tool, original, drops.get(), tile, breaker);
    }

    /** 按原生平台分布采样，再统一处理附魔。 */
    @Unique
    private static void finishDrops(BlockState state, ServerLevel world, BlockPos pos, ItemStack tool,
                                    Operation<Void> original, List<ItemEntity> drops, BlockEntity tile, Entity breaker) {
        Block block = state.getBlock();
        int base = 0;
        if (block instanceof DropExperienceAccessor ranged) base = ranged.getDropExperienceRange().sample(world.getRandom());
        else if (block instanceof CatalystExperienceAccessor catalyst) base = catalyst.getCatalystExperienceRange().sample(world.getRandom());
        else if (block instanceof RedStoneOreBlock) base = UniformInt.of(1, 5).sample(world.getRandom());
        else if (block instanceof SculkSensorBlock || block instanceof SculkShriekerBlock) base = 5;
        else if (block instanceof SpawnerBlock) base = 15 + world.getRandom().nextInt(15) + world.getRandom().nextInt(15);
        int amount = EnchantmentHelper.processBlockExperience(world, tool, base);
        deliverDrops(new BlockDropsEvent(world, pos, state, tile, drops, breaker, tool, amount), world::addFreshEntity,
                () -> original.call(state, world, pos, tool, false),
                points -> ((BlockDropsMixin) (Object) block).popExperience(world, pos, points));
    }

    /** 允许空列表独立发放经验；取消时三个结算步骤都不执行。 */
    @Unique
    private static void deliverDrops(BlockDropsEvent event, Consumer<ItemEntity> spawn, Runnable after, IntConsumer award) {
        CooEventBus.call(event);
        if (event.isCancelled()) return;
        event.getDrops().forEach(spawn);
        after.run();
        if (event.getDroppedExperience() > 0) award.accept(event.getDroppedExperience());
    }
}
