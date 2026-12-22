package nightkosh.gravestone_extended.structures.catacombs.dimension;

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
        // TODO Restore graves, trapped chests and the TNT underneath them together.
    }
}
