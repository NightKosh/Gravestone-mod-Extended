package nightkosh.gravestone_extended.structures.catacombs.dimension;

import net.minecraft.world.level.block.Blocks;

import static nightkosh.gravestone.helper.GraveGenerationHelper.EnumGraveTypeByEntity.HUMAN_GRAVES;
import static nightkosh.gravestone_extended.helper.GraveInventoryHelper.GraveContentType.TREASURY;
import static nightkosh.gravestone_extended.structures.catacombs.dimension.RoomBuilder.AIR;
import static nightkosh.gravestone_extended.structures.catacombs.dimension.RoomBuilder.BRICK;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
final class Treasury {
    private Treasury() {
    }

    static void build(RoomBuilder b) {
        b.fill(1, 1, 2, 5, 3, 6, AIR);
        b.masonry(0, 0, 1, 6, 0, 7);
        b.masonry(0, 4, 1, 6, 4, 7);
        b.masonry(0, 1, 2, 0, 3, 6);
        b.masonry(6, 1, 2, 6, 3, 6);
        b.masonry(0, 1, 1, 6, 3, 1);
        b.masonry(0, 1, 7, 6, 3, 7);
        b.fill(2, 1, 1, 4, 3, 1, AIR);
        b.masonry(2, 1, 0, 4, 3, 0);
        b.fill(1, 0, 0, 5, 0, 0, BRICK);
        b.fill(1, 4, 0, 5, 4, 0, BRICK);
        b.fill(1, 1, 0, 1, 3, 0, BRICK);
        b.fill(5, 1, 0, 5, 3, 0, BRICK);
        b.fill(3, 1, 4, 3, 3, 4, b.valuable());
        b.webs(1, 1, 1, 5, 3, 6);
        var right = b.right();
        var left = right.getOpposite();
        for (int z : new int[]{2, 4, 6}) {
            b.grave(1, 1, z, right, HUMAN_GRAVES, TREASURY);
            b.grave(5, 1, z, left, HUMAN_GRAVES, TREASURY);
        }
        var tnt = Blocks.TNT.defaultBlockState();
        for (int z : new int[]{3, 5}) {
            b.fill(0, 0, z, 1, 0, z, tnt);
            b.fill(5, 0, z, 6, 0, z, tnt);
            b.chest(1, 1, z, right);
            b.chest(5, 1, z, left);
        }
        b.place(tnt, 0, 0, 4);
        b.place(tnt, 6, 0, 4);
        b.fill(3, 0, 6, 3, 0, 7, tnt);
        b.chest(3, 1, 6, b.forward()
                .getOpposite());
    }
}
