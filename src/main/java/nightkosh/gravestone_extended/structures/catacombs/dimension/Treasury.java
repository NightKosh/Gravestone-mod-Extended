package nightkosh.gravestone_extended.structures.catacombs.dimension;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.block.Blocks;
import nightkosh.gravestone_extended.core.compatibility.WitheredLandsCompatibility;

import static nightkosh.gravestone.helper.GraveGenerationHelper.EnumGraveTypeByEntity.HUMAN_GRAVES;
import static nightkosh.gravestone_extended.helper.GraveInventoryHelper.GraveContentType.TREASURY;
import static nightkosh.gravestone_extended.structures.catacombs.dimension.RoomBuilder.*;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public final class Treasury {

    public static void build(RoomBuilder b) {
        b.fill(1, 1, 2, 5, 3, 6, AIR);
        // floor
        b.masonry(0, 0, 1, 6, 0, 7);
        b.place(TNT, 0, 0, 4);
        b.place(TNT, 6, 0, 4);
        b.fill(0, 0, 3, 1, 0, 3, TNT);
        b.fill(5, 0, 3, 6, 0, 3, TNT);
        b.fill(0, 0, 5, 1, 0, 5, TNT);
        b.fill(5, 0, 5, 6, 0, 5, TNT);
        b.fill(3, 0, 6, 3, 0, 7, TNT);
        // ceiling
        b.masonry(0, 4, 1, 6, 4, 7);
        // walls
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
        // other
        b.webs(1, 1, 1, 5, 3, 6);
        b.bonePiles(1, 1, 5, 6);
        // graves
        var right = b.right();
        var left = right.getOpposite();
        for (int z : new int[]{2, 4, 6}) {
            b.grave(1, 1, z, right, HUMAN_GRAVES, TREASURY);
            b.grave(5, 1, z, left, HUMAN_GRAVES, TREASURY);
        }
        // pillar
        b.fill(3, 1, 4, 3, 3, 4, b.valuable());
        b.spawner(3, 0, 4, getSpawnerMob());
        // chests
        b.chest(3, 1, 6, b.forward().getOpposite());
        b.chest(1, 1, 3, right);
        b.chest(5, 1, 3, left);
        b.chest(1, 1, 5, right);
        b.chest(5, 1, 5, left);
    }

    private static EntityType<?> getSpawnerMob() {
        return BuiltInRegistries.ENTITY_TYPE
                .get(WitheredLandsCompatibility.POSSESSED_ARMOR)
                .<EntityType<?>>map(Holder::value)
                .orElse(EntityTypes.ZOMBIE);
    }

}
