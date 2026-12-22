package nightkosh.gravestone_extended.structures.catacombs.dimension;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
final class Crossing {
    private Crossing() {
    }

    static void decorate(RoomBuilder builder, Direction forward) {
        var stairs = Blocks.NETHER_BRICK_STAIRS.defaultBlockState();
        for (int side : new int[]{-1, 1}) {
            var inward = side < 0
                    ? forward.getClockWise()
                    : forward.getCounterClockWise();
            for (int end : new int[]{-1, 1}) {
                int z = 6 + 5 * end;
                for (int y = 1; y <= 4; y++) {
                    builder.set(2 * side, y, 6 + 2 * end, builder.masonry());
                }
                builder.set(5 * side, 1, z, Blocks.NETHERRACK.defaultBlockState());
                builder.set(5 * side, 2, z, Blocks.FIRE.defaultBlockState());
                var along = end < 0
                        ? forward
                        : forward.getOpposite();
                builder.set(5 * side, 1, z - end, stairs.setValue(StairBlock.FACING, along));
                builder.set(4 * side, 1, z, stairs.setValue(StairBlock.FACING, inward));
                builder.set(4 * side, 1, z - end, stairs.setValue(StairBlock.FACING, inward));
            }
        }
        // TODO Restore the central spawner with the other room contents.
    }
}
