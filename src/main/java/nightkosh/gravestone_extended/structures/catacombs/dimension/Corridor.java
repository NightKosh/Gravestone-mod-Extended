package nightkosh.gravestone_extended.structures.catacombs.dimension;

import static nightkosh.gravestone_extended.structures.catacombs.dimension.RoomBuilder.AIR;
import static nightkosh.gravestone_extended.structures.catacombs.dimension.RoomBuilder.BRICK;
import static nightkosh.gravestone_extended.structures.catacombs.dimension.RoomBuilder.NIGHT_STONE;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
final class Corridor {
    private Corridor() {
    }

    static void build(RoomBuilder b) {
        b.fill(1, 1, 0, 3, 3, 3, AIR);
        b.masonry(0, 0, 1, 4, 0, 3);
        b.fill(0, 0, 0, 4, 0, 0, NIGHT_STONE);
        b.fill(0, 4, 0, 4, 4, 3, BRICK);
        b.masonry(0, 1, 1, 0, 3, 3);
        b.masonry(4, 1, 1, 4, 3, 3);
        b.masonry(0, 0, 4, 4, 4, 4);
        b.fill(0, 1, 0, 0, 3, 0, BRICK);
        b.fill(4, 1, 0, 4, 3, 0, BRICK);
        b.webs(1, 1, 0, 3, 3, 3);
        b.bonePiles(1, 1, 4, 4);
    }
}
