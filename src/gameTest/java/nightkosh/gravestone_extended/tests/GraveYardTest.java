package nightkosh.gravestone_extended.tests;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import nightkosh.gravestone.api.grave.EnumGraveType;
import nightkosh.gravestone.block.BlockGraveStone;
import nightkosh.gravestone.block_entity.GraveStoneBlockEntity;
import nightkosh.gravestone_extended.core.GSEAttachments;

import java.util.HashSet;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
final class GraveYardTest {
    private static final int SIZE = 90;
    private static final int LAST = SIZE - 1;
    private static final int WATER_COLUMN = 7;

    static BlockPos prepare(ServerLevel level, ChunkPos chunk) {
        int x = chunk.getMiddleBlockX();
        int z = chunk.getMiddleBlockZ();
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        var corner = new BlockPos(x - SIZE / 2, y, z - SIZE / 2);
        // The test preset has sandstone at the surface. Provide shovel terrain for the graves.
        for (var ground : BlockPos.betweenClosed(corner.below(), corner.offset(LAST, -1, LAST))) {
            level.setBlock(ground, Blocks.SAND.defaultBlockState(), Block.UPDATE_CLIENTS);
        }
        level.setBlock(corner.offset(WATER_COLUMN, -1, 0), Blocks.WATER.defaultBlockState(), Block.UPDATE_CLIENTS);
        return corner;
    }

    static void checkFeature(GameTestHelper helper, BlockPos target) {
        var level = helper.getLevel();
        var chunk = ChunkPos.containing(target);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                level.getChunk(chunk.x() + dx, chunk.z() + dz);
            }
        }
        var corner = prepare(level, chunk);
        var server = level.getServer();
        server.getCommands()
                .performPrefixedCommand(server.createCommandSourceStack(level),
                        "place feature gravestone_extended:catacombs/graveyard " +
                                chunk.getMiddleBlockX() + " " + target.getY() + " " + chunk.getMiddleBlockZ());
        check(helper, corner, Direction.NORTH);
        helper.assertTrue(level.isEmptyBlock(corner.offset(45, 0, 45)), "Standalone graveyard built a mausoleum");
    }

    static void check(GameTestHelper helper, BlockPos corner, Direction expectedGate) {
        var level = helper.getLevel();
        Direction gate = null;
        for (var direction : Direction.Plane.HORIZONTAL) {
            var start = corner;
            if (direction.getAxisDirection() == Direction.AxisDirection.POSITIVE) {
                start = corner.relative(direction, LAST);
            }
            var across = Direction.get(Direction.AxisDirection.POSITIVE, direction.getClockWise()
                    .getAxis());
            boolean entrance = level.isEmptyBlock(start.relative(across, 44));
            if (entrance) {
                helper.assertTrue(gate == null, "Duplicate graveyard gate");
                gate = direction;
            }
            for (int i = 0; i < SIZE; i++) {
                var base = start.relative(across, i);
                if (direction == Direction.NORTH && i == WATER_COLUMN) {
                    helper.assertTrue(level.isEmptyBlock(base) && level.isEmptyBlock(base.above()), "Fence over water");
                } else if (entrance && (i == 44 || i == 45)) {
                    helper.assertTrue(level.isEmptyBlock(base) && level.isEmptyBlock(base.above(2)) &&
                            level.getBlockState(base.above(5))
                                    .is(Blocks.STONE_BRICK_SLAB), "Invalid gate at " + base);
                } else {
                    for (int y = 0; y < 4; y++) {
                        helper.assertTrue(!level.isEmptyBlock(base.above(y)), "Fence gap at " + base);
                    }
                }
            }
        }
        helper.assertTrue(gate != null && (expectedGate == null || gate == expectedGate), "Missing or misplaced gate");
        var plots = new HashSet<BlockPos>();
        int graves = 0;
        int bushes = 0;
        for (var pos : BlockPos.betweenClosed(corner, corner.offset(LAST, 0, LAST))) {
            var state = level.getBlockState(pos);
            if (state.getBlock() instanceof BlockGraveStone block) {
                helper.assertTrue(state.getValue(BlockGraveStone.FACING) == gate, "Wrong facing at " + pos);
                helper.assertTrue(block.graveType != EnumGraveType.CAT_GRAVE_STONE &&
                        block.graveType != EnumGraveType.DOG_GRAVE_STONE &&
                        block.graveType != EnumGraveType.HORSE_GRAVE_STONE, "Pet grave at " + pos);
                helper.assertTrue(level.getBlockEntity(pos) instanceof GraveStoneBlockEntity grave &&
                        grave.isSpawner() && !grave.getInventory()
                                .isEmpty(), "Missing spawner or loot at " + pos);
                var center = level.getBlockEntity(pos)
                        .getExistingDataOrNull(GSEAttachments.GRAVE_GROUP_CENTER.get());
                helper.assertTrue(center != null && Math.abs(center.getX() - pos.getX()) <= 6 &&
                        Math.abs(center.getZ() - pos.getZ()) <= 6, "Wrong plot for " + pos);
                plots.add(center);
                graves++;
            } else if (state.is(Blocks.DEAD_BUSH)) {
                bushes++;
            }
        }
        helper.assertTrue(plots.size() == 47, "Unexpected number of grave groups " + plots.size());
        // 47 plots of 36 positions, with 40% occupancy on flat ground.
        helper.assertTrue(graves > 500 && graves < 850, "Unexpected grave count " + graves);
        helper.assertTrue(bushes > 0, "Missing dead bushes");
    }
}
