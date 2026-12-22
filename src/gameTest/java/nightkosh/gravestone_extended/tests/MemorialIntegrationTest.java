package nightkosh.gravestone_extended.tests;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import nightkosh.gravestone.helper.GraveStoneHelper;
import nightkosh.gravestone.packet.ChiselMessageToServer;
import nightkosh.gravestone_extended.block.enums.EnumMemorialType;
import nightkosh.gravestone_extended.block_entity.MemorialBlockEntity;
import nightkosh.gravestone_extended.core.GSEBlocks;

/**
 * Gravestone mod - Extended
 * Checks that each model has exactly one inscription and cleans up all its parts.
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
final class MemorialIntegrationTest {

    static void check(GameTestHelper helper) {
        var level = helper.getLevel();
        var pos = helper.absolutePos(new BlockPos(0, 2, 0));
        String text = "Первая строка\nВторая \"строка\"";
        for (var facing : Direction.Plane.HORIZONTAL) {
            for (var entry : GSEBlocks.MEMORIALS) {
                var block = entry.get();

                var state = block.defaultBlockState()
                        .setValue(HorizontalDirectionalBlock.FACING, facing);
                level.setBlockAndUpdate(pos, state);
                block.setPlacedBy(level, pos, state, null, new ItemStack(block));
                var memorial = (MemorialBlockEntity) level.getBlockEntity(pos);
                new ChiselMessageToServer(pos.getX(), pos.getY(), pos.getZ(), text).applyTo(memorial);
                memorial.setAge(42);

                if (block.type == EnumMemorialType.OBELISK) {
                    var side = pos.relative(facing);
                    var shaft = pos.above();
                    var step = level.getBlockState(side)
                            .getShape(level, side);
                    helper.assertTrue(Math.abs(step.max(Direction.Axis.Y) - 2.0 / 3) < 0.00001,
                            "Incorrect obelisk step height");
                    var column = level.getBlockState(shaft)
                            .getShape(level, shaft);
                    helper.assertTrue(column.bounds().getXsize() == 1, "Obelisk shaft too narrow");
                }

                for (var part : block.type.parts) {
                    var target = pos.offset(part.offset(facing));
                    helper.assertTrue(level.getBlockState(target).is(GSEBlocks.MEMORIAL_PART.get()), "Missing " + part);
                    helper.assertTrue(level.getBlockEntity(target) == null, "Unexpected part entity");
                    if (block.type == EnumMemorialType.CELTIC_CROSS) {
                        var shape = level.getBlockState(target)
                                .getShape(level, target);
                        helper.assertTrue(!shape.isEmpty(), "Missing cross collision for " + part);
                    }
                }
                var last = block.type.parts.getLast();
                level.destroyBlock(pos.offset(last.offset(facing)), true);
                helper.assertTrue(level.isEmptyBlock(pos), "Base left after breaking " + last);
                for (var part : block.type.parts) {
                    helper.assertTrue(level.isEmptyBlock(pos.offset(part.offset(facing))), "Orphan " + part);
                }
                var drops = level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(1),
                        item -> item.getItem().is(block.asItem()));
                helper.assertTrue(drops.size() == 1, "Expected exactly one drop from " + block);
                var drop = drops.getFirst();
                var stack = drop.getItem();
                drop.discard();
                level.setBlockAndUpdate(pos, state);
                block.setPlacedBy(level, pos, state, null, stack);
                var restored = (MemorialBlockEntity) level.getBlockEntity(pos);
                helper.assertTrue(restored.getAge() == 42, "Age lost");
                var inscription = GraveStoneHelper.readInscription(restored.getDeathMessageJson(), level.registryAccess());
                helper.assertTrue(text.equals(inscription.getString()), "Multiline inscription lost");
                level.removeBlock(pos, false);
            }
        }
        helper.succeed();
    }
}
