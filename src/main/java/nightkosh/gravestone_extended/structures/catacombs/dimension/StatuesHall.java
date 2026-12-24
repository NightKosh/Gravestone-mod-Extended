package nightkosh.gravestone_extended.structures.catacombs.dimension;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import nightkosh.gravestone_extended.core.compatibility.WitheredLandsCompatibility;

import java.util.ArrayList;
import java.util.List;

import static nightkosh.gravestone_extended.structures.catacombs.dimension.RoomBuilder.AIR;
import static nightkosh.gravestone_extended.structures.catacombs.dimension.RoomBuilder.BRICK;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
final class StatuesHall {

    private static List<Identifier> MOBS = List.of(
            WitheredLandsCompatibility.SKELETON,
            WitheredLandsCompatibility.POSSESSED_ARMOR);

    private StatuesHall() {
    }

    static void build(RoomBuilder b) {
        b.fill(1, 1, 1, 9, 4, 17, AIR);
        b.fill(4, 1, 0, 6, 3, 0, AIR);
        b.masonry(1, 0, 1, 9, 0, 17);
        b.masonry(1, 5, 1, 9, 5, 17);
        b.masonry(0, 1, 1, 0, 4, 17);
        b.masonry(10, 1, 1, 10, 4, 17);
        b.masonry(1, 1, 0, 2, 4, 0);
        b.masonry(8, 1, 0, 9, 4, 0);
        b.masonry(1, 1, 18, 2, 4, 18);
        b.masonry(8, 1, 18, 9, 4, 18);
        for (int y : new int[]{0, 5}) {
            for (int x : new int[]{0, 3, 7, 10}) {
                b.fill(x, y, 0, x, y, 18, BRICK);
            }
            for (int z = 0; z <= 18; z += 3) {
                b.fill(1, y, z, 9, y, z, BRICK);
            }
        }
        for (int z = 0; z <= 18; z += 3) {
            b.fill(0, 1, z, 0, 4, z, BRICK);
            b.fill(10, 1, z, 10, 4, z, BRICK);
        }
        b.fill(3, 1, 0, 3, 4, 0, BRICK);
        b.fill(7, 1, 0, 7, 4, 0, BRICK);
        b.fill(3, 4, 0, 7, 4, 0, BRICK);
        b.fill(3, 1, 18, 3, 4, 18, BRICK);
        b.fill(7, 1, 18, 7, 4, 18, BRICK);
        b.fill(3, 4, 18, 7, 4, 18, BRICK);
        b.masonry(4, 1, 18, 6, 3, 18);
        b.webs(1, 1, 1, 9, 4, 17);
        var right = b.right();
        var left = right.getOpposite();
        var mobs = statueMobs();
        for (int z : new int[]{6, 12}) {
            b.chest(3, 0, z, right);
            b.chest(7, 0, z, left);
        }
        for (int x : new int[]{3, 7}) {
            for (int z : new int[]{3, 9, 15}) {
                var random = b.randomAt(x, 0, z);
                b.spawner(x, 0, z, mobs.get(random.nextInt(mobs.size())));
            }
        }
        for (int z = 3; z <= 15; z += 3) {
            b.statue(3, 1, z, right);
            b.statue(7, 1, z, left);
        }
        b.bonePiles(1, 1, 10, 18);
    }

    private static List<EntityType<?>> statueMobs() {
        var mobs = new ArrayList<EntityType<?>>();
        mobs.add(EntityTypes.ZOMBIE);
        for (var id : MOBS) {
            BuiltInRegistries.ENTITY_TYPE.get(id)
                    .map(Holder::value)
                    .ifPresent(mobs::add);
        }
        return mobs;
    }
}
