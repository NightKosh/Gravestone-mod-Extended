package nightkosh.gravestone_extended.structures.catacombs.dimension;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.properties.SlabType;

import static nightkosh.gravestone.helper.GraveGenerationHelper.EnumGraveTypeByEntity.HUMAN_GRAVES;
import static nightkosh.gravestone_extended.helper.GraveInventoryHelper.GraveContentType.RANDOM;
import static nightkosh.gravestone_extended.structures.catacombs.dimension.RoomBuilder.AIR;
import static nightkosh.gravestone_extended.structures.catacombs.dimension.RoomBuilder.BLIGHTWATER;
import static nightkosh.gravestone_extended.structures.catacombs.dimension.RoomBuilder.BRICK;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
final class Bridge {
    private static final int BROKEN_BRIDGE_PERCENT = 40;

    private Bridge() {
    }

    static void build(RoomBuilder b) {
        b.fill(3, 3, 1, 9, 12, 6, AIR);
        b.fill(1, 9, 1, 2, 10, 6, AIR);
        b.fill(10, 9, 1, 11, 10, 6, AIR);
        b.fill(2, 0, 0, 10, 0, 7, BRICK);
        b.fill(2, 13, 0, 10, 13, 7, BRICK);
        b.fill(3, 1, 0, 9, 12, 0, BRICK);
        b.fill(3, 1, 7, 9, 12, 7, BRICK);
        b.masonry(2, 1, 0, 2, 8, 7);
        b.masonry(2, 11, 0, 2, 12, 7);
        b.masonry(10, 1, 0, 10, 8, 7);
        b.masonry(10, 11, 0, 10, 12, 7);
        b.masonry(1, 8, 0, 1, 8, 7);
        b.masonry(1, 11, 0, 1, 11, 7);
        b.masonry(11, 8, 0, 11, 8, 7);
        b.masonry(11, 11, 0, 11, 11, 7);
        b.masonry(0, 9, 0, 0, 10, 7);
        b.masonry(12, 9, 0, 12, 10, 7);
        b.masonry(1, 9, 0, 2, 10, 0);
        b.masonry(1, 9, 7, 2, 10, 7);
        b.masonry(10, 9, 0, 11, 10, 0);
        b.masonry(10, 9, 7, 11, 10, 7);
        b.fill(3, 1, 1, 9, 2, 6, BLIGHTWATER);
        var slab = Blocks.NETHER_BRICK_SLAB.defaultBlockState()
                .setValue(SlabBlock.TYPE, SlabType.TOP);
        b.fill(6, 8, 1, 6, 8, 6, slab);
        if (b.roll(BROKEN_BRIDGE_PERCENT)) {
            b.place(AIR, 6, 8, 5);
        }
        b.masonry(5, 9, 7, 7, 11, 7);
        var right = b.right();
        var left = right.getOpposite();
        for (int z : new int[]{1, 2, 3, 4, 5, 6}) {
            b.grave(1, 9, z, right, HUMAN_GRAVES, RANDOM);
            b.grave(11, 9, z, left, HUMAN_GRAVES, RANDOM);
        }
    }
}
