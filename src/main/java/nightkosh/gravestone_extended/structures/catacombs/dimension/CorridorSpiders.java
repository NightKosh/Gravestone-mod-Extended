package nightkosh.gravestone_extended.structures.catacombs.dimension;

import nightkosh.gravestone_extended.core.GSEBlocks;

import static nightkosh.gravestone_extended.structures.catacombs.dimension.RoomBuilder.AIR;
import static nightkosh.gravestone_extended.structures.catacombs.dimension.RoomBuilder.BRICK;
import static nightkosh.gravestone_extended.structures.catacombs.dimension.RoomBuilder.NIGHT_STONE;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public final class CorridorSpiders {

    public static void build(RoomBuilder b) {
        b.fill(1, 1, 0, 3, 3, 11, AIR);
        for (int z = 0; z < 12; z += 4) {
            // floor
            b.masonry(0, 0, 1 + z, 4, 0, 3 + z);
            b.fill(0, 0, z, 4, 0, z, NIGHT_STONE);
            // ceiling
            b.fill(0, 4, z, 4, 4, 3 + z, BRICK);
            // walls
            b.masonry(0, 1, 1 + z, 0, 3, 3 + z);
            b.masonry(4, 1, 1 + z, 4, 3, 3 + z);
            b.fill(0, 1, z, 0, 3, z, BRICK);
            b.fill(4, 1, z, 4, 3, z, BRICK);
        }
        // end
        b.masonry(0, 0, 12, 4, 4, 12);

        b.webs(1, 1, 0, 3, 3, 11);
        b.place(GSEBlocks.SPAWNER_SPIDER.get().defaultBlockState(), 2, 1, 6);
    }

}
