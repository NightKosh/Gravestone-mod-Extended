package nightkosh.gravestone_extended.structures.catacombs.dimension;

import net.minecraft.world.level.block.state.properties.Half;

import static nightkosh.gravestone.helper.GraveGenerationHelper.EnumGraveTypeByEntity.HUMAN_GRAVES;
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
final class GraveHall {
    private GraveHall() {
    }

    static void build(RoomBuilder b) {
        b.fill(1, 1, 1, 15, 5, 17, AIR);
        b.fill(7, 1, 0, 9, 3, 1, AIR);
        b.fill(7, 1, 17, 9, 3, 17, AIR);
        b.masonry(7, 1, 18, 9, 3, 18);
        b.fill(1, 0, 1, 1, 0, 17, BRICK);
        b.fill(15, 0, 1, 15, 0, 17, BRICK);
        b.fill(5, 0, 3, 5, 0, 15, BRICK);
        b.fill(11, 0, 3, 11, 0, 15, BRICK);
        b.fill(2, 0, 1, 14, 0, 1, BRICK);
        b.fill(2, 0, 6, 14, 0, 6, BRICK);
        b.fill(2, 0, 12, 14, 0, 12, BRICK);
        b.fill(2, 0, 17, 14, 0, 17, BRICK);
        b.fill(5, 0, 0, 11, 0, 2, BRICK);
        b.fill(5, 0, 16, 11, 0, 18, BRICK);
        b.masonry(2, 0, 2, 4, 0, 5);
        b.masonry(6, 0, 3, 10, 0, 5);
        b.masonry(12, 0, 2, 14, 0, 5);
        b.masonry(2, 0, 7, 4, 0, 11);
        b.masonry(6, 0, 7, 10, 0, 11);
        b.masonry(12, 0, 7, 14, 0, 11);
        b.masonry(2, 0, 13, 4, 0, 16);
        b.masonry(6, 0, 13, 10, 0, 15);
        b.masonry(12, 0, 13, 14, 0, 16);
        b.fill(1, 6, 1, 1, 6, 17, BRICK);
        b.fill(15, 6, 1, 15, 6, 17, BRICK);
        b.fill(5, 6, 3, 5, 6, 15, BRICK);
        b.fill(11, 6, 3, 11, 6, 15, BRICK);
        b.fill(2, 6, 1, 14, 6, 1, BRICK);
        b.fill(2, 6, 6, 14, 6, 6, BRICK);
        b.fill(2, 6, 12, 14, 6, 12, BRICK);
        b.fill(2, 6, 17, 14, 6, 17, BRICK);
        b.fill(5, 4, 0, 11, 6, 2, BRICK);
        b.fill(5, 4, 16, 11, 6, 18, BRICK);
        b.masonry(2, 6, 2, 4, 6, 5);
        b.masonry(6, 6, 3, 10, 6, 5);
        b.masonry(12, 6, 2, 14, 6, 5);
        b.masonry(2, 6, 7, 4, 6, 11);
        b.masonry(6, 6, 7, 10, 6, 11);
        b.masonry(12, 6, 7, 14, 6, 11);
        b.masonry(2, 6, 13, 4, 6, 16);
        b.masonry(6, 6, 13, 10, 6, 15);
        b.masonry(12, 6, 13, 14, 6, 16);
        b.fill(1, 1, 1, 1, 5, 1, BRICK);
        b.fill(15, 1, 1, 15, 5, 1, BRICK);
        b.fill(1, 1, 6, 1, 5, 6, BRICK);
        b.fill(15, 1, 6, 15, 5, 6, BRICK);
        b.fill(1, 1, 12, 1, 5, 12, BRICK);
        b.fill(15, 1, 12, 15, 5, 12, BRICK);
        b.fill(1, 1, 17, 1, 5, 17, BRICK);
        b.fill(15, 1, 17, 15, 5, 17, BRICK);
        b.fill(1, 3, 1, 1, 3, 17, BRICK);
        b.fill(15, 3, 1, 15, 3, 17, BRICK);
        b.fill(2, 3, 1, 4, 3, 1, BRICK);
        b.fill(12, 3, 1, 14, 3, 1, BRICK);
        b.fill(2, 3, 17, 4, 3, 17, BRICK);
        b.fill(12, 3, 17, 14, 3, 17, BRICK);
        b.fill(5, 1, 0, 6, 3, 2, BRICK);
        b.fill(10, 1, 0, 11, 3, 2, BRICK);
        b.fill(5, 1, 16, 6, 3, 18, BRICK);
        b.fill(10, 1, 16, 11, 3, 18, BRICK);
        b.masonry(0, 0, 0, 0, 6, 18);
        b.masonry(16, 0, 0, 16, 6, 18);
        b.masonry(0, 0, 0, 4, 6, 0);
        b.masonry(12, 0, 0, 16, 6, 0);
        b.masonry(0, 0, 18, 4, 6, 18);
        b.masonry(12, 0, 18, 16, 6, 18);
        b.fill(7, 0, 6, 9, 0, 6, NIGHT_STONE);
        b.fill(7, 0, 12, 9, 0, 12, NIGHT_STONE);
        for (int x : new int[]{5, 11}) {
            for (int z : new int[]{6, 12}) {
                b.fill(x, 1, z, x, 5, z, BRICK);
                b.trim(x, 1, z, Half.BOTTOM);
                b.trim(x, 5, z, Half.TOP);
            }
        }
        b.webs(3, 1, 3, 13, 5, 15);
        var right = b.right();
        var left = right.getOpposite();
        var forward = b.forward();
        var back = forward.getOpposite();
        for (int y : new int[]{1, 4}) {
            for (int z : new int[]{2, 5, 8, 10, 13, 16}) {
                b.grave(1, y, z, right, HUMAN_GRAVES, RANDOM);
                b.grave(15, y, z, left, HUMAN_GRAVES, RANDOM);
            }
            for (int x : new int[]{3, 13}) {
                b.grave(x, y, 1, forward, HUMAN_GRAVES, RANDOM);
                b.grave(x, y, 17, back, HUMAN_GRAVES, RANDOM);
            }
        }
        b.bonePiles(3, 3, 13, 15);
    }
}
