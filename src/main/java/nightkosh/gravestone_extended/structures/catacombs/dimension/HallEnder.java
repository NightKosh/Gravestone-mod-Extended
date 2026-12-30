package nightkosh.gravestone_extended.structures.catacombs.dimension;

import net.minecraft.world.entity.EntityTypes;

import static nightkosh.gravestone_extended.structures.catacombs.dimension.RoomBuilder.AIR;
import static nightkosh.gravestone_extended.structures.catacombs.dimension.RoomBuilder.BRICK;
import static nightkosh.gravestone_extended.structures.catacombs.dimension.RoomBuilder.NIGHT_STONE;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public final class HallEnder {

    public static void build(RoomBuilder b) {
        b.fill(1, 1, 1, 11, 3, 17, AIR);
        // floor
        b.masonry(0, 0, 0, 12, 0, 18);
        b.fill(0, 0, 3, 12, 0, 3, BRICK);
        b.fill(0, 0, 6, 12, 0, 6, BRICK);
        b.fill(0, 0, 9, 12, 0, 9, BRICK);
        b.fill(0, 0, 12, 12, 0, 12, BRICK);
        b.fill(0, 0, 15, 12, 0, 15, BRICK);
        b.fill(3, 0, 1, 3, 0, 17, BRICK);
        b.fill(6, 0, 1, 6, 0, 17, BRICK);
        b.fill(9, 0, 1, 9, 0, 17, BRICK);
        b.fill(4, 0, 3, 8, 0, 3, NIGHT_STONE);
        // ceiling
        b.fill(0, 4, 0, 12, 4, 18, BRICK);
        // walls
        b.masonry(0, 1, 0, 0, 3, 18);
        b.masonry(12, 1, 0, 12, 3, 18);
        b.masonry(1, 1, 0, 2, 3, 0);
        b.masonry(10, 1, 0, 11, 3, 0);
        b.masonry(1, 1, 18, 2, 3, 18);
        b.masonry(10, 1, 18, 11, 3, 18);
        b.fill(3, 0, 0, 9, 3, 0, BRICK);
        b.fill(3, 0, 18, 9, 3, 18, BRICK);
        b.masonry(5, 1, 18, 7, 3, 18);
        //other
        b.webs(1, 1, 1, 11, 3, 17);
        b.bonePiles(1, 1, 11, 17);
        // columns
        for (int x = 0; x <= 12; x += 3) {
            for (int z = 3; z <= 15; z += 3) {
                b.fill(x, 1, z, x, 3, z, BRICK);
            }
        }
        b.spawner(3, 0, 3, EntityTypes.ENDERMAN);
        b.spawner(3, 0, 15, EntityTypes.ENDERMAN);
        b.spawner(9, 0, 3, EntityTypes.ENDERMAN);
        b.spawner(9, 0, 15, EntityTypes.ENDERMAN);
        b.spawner(6, 0, 9, EntityTypes.ENDERMAN);
    }

}
