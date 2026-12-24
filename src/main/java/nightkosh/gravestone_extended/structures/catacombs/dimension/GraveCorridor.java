package nightkosh.gravestone_extended.structures.catacombs.dimension;

import static nightkosh.gravestone.helper.GraveGenerationHelper.EnumGraveTypeByEntity.ALL_GRAVES;
import static nightkosh.gravestone_extended.helper.GraveInventoryHelper.GraveContentType.RANDOM;
import static nightkosh.gravestone_extended.structures.catacombs.dimension.RoomBuilder.AIR;
import static nightkosh.gravestone_extended.structures.catacombs.dimension.RoomBuilder.BRICK;
import static nightkosh.gravestone_extended.structures.catacombs.dimension.RoomBuilder.NIGHT_STONE;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
final class GraveCorridor {
    private GraveCorridor() {
    }

    static void build(RoomBuilder b) {
        b.fill(1, 1, 1, 5, 3, 3, AIR);
        b.fill(2, 1, 0, 4, 3, 0, AIR);
        b.masonry(2, 0, 1, 4, 0, 3);
        b.fill(1, 0, 0, 5, 0, 0, NIGHT_STONE);
        b.fill(1, 0, 4, 5, 0, 4, BRICK);
        b.fill(1, 0, 1, 1, 0, 3, BRICK);
        b.fill(5, 0, 1, 5, 0, 3, BRICK);
        b.fill(1, 4, 0, 5, 4, 4, BRICK);
        b.masonry(0, 0, 1, 0, 4, 3);
        b.masonry(6, 0, 1, 6, 4, 3);
        b.masonry(2, 0, 4, 4, 4, 4);
        b.fill(1, 1, 0, 1, 3, 0, BRICK);
        b.fill(1, 1, 4, 1, 3, 4, BRICK);
        b.fill(5, 1, 0, 5, 3, 0, BRICK);
        b.fill(5, 1, 4, 5, 3, 4, BRICK);
        b.webs(2, 1, 2, 5, 3, 3);
        var right = b.right();
        var left = right.getOpposite();
        for (int z : new int[]{1, 2, 3}) {
            b.grave(1, 1, z, right, ALL_GRAVES, RANDOM);
            b.grave(5, 1, z, left, ALL_GRAVES, RANDOM);
        }
        b.chest(3, 1, 2, b.forward()
                .getOpposite());
        b.bonePiles(2, 2, 5, 3);
    }
}
