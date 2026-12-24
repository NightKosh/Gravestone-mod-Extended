package nightkosh.gravestone_extended.tests;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.DirectionalPlaceContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import nightkosh.gravestone_extended.block.BlockExecution;
import nightkosh.gravestone_extended.block_entity.ExecutionBlockEntity;
import nightkosh.gravestone_extended.core.GSEBlocks;
import nightkosh.gravestone_extended.core.GSEItems;

import java.util.List;

final class ExecutionTest {
    static void check(GameTestHelper helper) {
        var level = helper.getLevel();
        var pos = helper.absolutePos(new BlockPos(0, 2, 0));
        for (var holder : List.of(GSEBlocks.GALLOWS, GSEBlocks.GIBBET, GSEBlocks.STOCKS, GSEBlocks.BURNING_STAKE)) {
            var block = holder.get();
            var recipeId = holder.getId()
                    .withPrefix("execution/");
            helper.assertTrue(level.recipeAccess()
                    .byKey(ResourceKey.create(Registries.RECIPE, recipeId))
                    .isPresent(), "Missing recipe " + block);
            for (var facing : Direction.Plane.HORIZONTAL) {
                checkPlacement(helper, pos, block, facing);
            }
        }
        helper.succeed();
    }

    private static void checkPlacement(GameTestHelper helper, BlockPos pos, BlockExecution block, Direction facing) {
        var level = helper.getLevel();
        var stack = new ItemStack(block);
        var context = new DirectionalPlaceContext(level, pos, facing.getOpposite(), stack, Direction.UP);
        var end = block.type.parts.getLast()
                .position(pos, facing);
        level.setBlockAndUpdate(end, Blocks.STONE.defaultBlockState());
        helper.assertTrue(block.getStateForPlacement(context) == null, "Obstruction ignored " + block);
        level.removeBlock(end, false);
        var item = (BlockItem) stack.getItem();
        helper.assertTrue(item.place(context)
                .consumesAction(), "Cannot place " + block + facing);
        var state = level.getBlockState(pos);
        helper.assertTrue(state.is(block) && state.getValue(BlockExecution.FACING) == facing, "Wrong facing");
        for (var part : block.type.parts) {
            helper.assertTrue(level.getBlockState(part.position(pos, facing))
                    .is(GSEBlocks.EXECUTION_PART.get()), "Missing part " + part);
        }
        var storage = (ExecutionBlockEntity) level.getBlockEntity(pos);
        var corpse = new ItemStack(GSEItems.CORPSE_VILLAGER.get());
        corpse.set(DataComponents.CUSTOM_NAME, Component.literal("Test"));
        var initial = storage.getCorpse();
        helper.assertTrue(initial.isEmpty() && !storage.setCorpse(new ItemStack(Items.STICK)) &&
                !storage.setCorpse(corpse.copyWithCount(2)) && storage.setCorpse(corpse), "Invalid storage");
        var saved = storage.saveWithFullMetadata(level.registryAccess());
        var loaded = BlockEntity.loadStatic(pos, state, saved, level.registryAccess());
        helper.assertTrue(loaded instanceof ExecutionBlockEntity restored &&
                ItemStack.matches(corpse, restored.getCorpse()), "Corpse data lost");
        level.destroyBlock(end, true);
        var drops = level.getEntitiesOfClass(ItemEntity.class, new AABB(pos),
                entity -> entity.isAlive() && (entity.getItem().is(block.asItem()) ||
                        entity.getItem().is(GSEItems.CORPSE_VILLAGER.get())));
        int blocks = 0;
        int corpses = 0;
        for (var entity : drops) {
            var drop = entity.getItem();
            if (drop.is(block.asItem())) {
                blocks += drop.getCount();
            } else if (ItemStack.matches(corpse, drop)) {
                corpses++;
            }
            entity.discard();
        }
        helper.assertTrue(blocks == 1 && corpses == 1, "Wrong drops for " + block + " " + blocks + "/" + corpses);
        helper.assertTrue(level.isEmptyBlock(pos), "Base left behind " + block);
        for (var part : block.type.parts) {
            helper.assertTrue(level.isEmptyBlock(part.position(pos, facing)), "Part left behind " + part);
        }
    }
}
