package nightkosh.gravestone_extended.structures.catacombs.dimension;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import nightkosh.gravestone_extended.core.compatibility.WitheredLandsCompatibility;

import static nightkosh.gravestone_extended.structures.catacombs.dimension.RoomBuilder.AIR;
import static nightkosh.gravestone_extended.structures.catacombs.dimension.RoomBuilder.BLIGHTWATER;
import static nightkosh.gravestone_extended.structures.catacombs.dimension.RoomBuilder.BRICK;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
final class CreeperRoom {
    private CreeperRoom() {
    }

    static void build(RoomBuilder b) {
        int yStart = RoomType.CREEPER_ROOM.belowFloor;
        int ceilingLevel = RoomType.CREEPER_ROOM.height - 1;
        b.fill(1, 1, 1, 9, 12, 9, AIR);
        b.fill(4, 1, 4, 4, 8, 4, BRICK);
        b.fill(4, 1, 6, 4, 8, 6, BRICK);
        b.fill(6, 1, 4, 6, 8, 4, BRICK);
        b.fill(6, 1, 6, 6, 8, 6, BRICK);
        b.fill(0, 0, 0, 10, 0, 10, BRICK);
        b.fill(0, 1, 0, 10, 8, 0, BRICK);
        b.fill(0, 1, 10, 10, 8, 10, BRICK);
        b.fill(0, 1, 1, 0, 8, 9, BRICK);
        b.fill(10, 1, 1, 10, 8, 9, BRICK);
        b.fill(4, yStart, 1, 4, yStart, 4, BRICK);
        b.fill(6, yStart, 1, 6, yStart, 4, BRICK);
        b.fill(4, yStart, 6, 4, yStart, 9, BRICK);
        b.fill(6, yStart, 6, 6, yStart, 9, BRICK);
        b.fill(1, yStart, 4, 3, yStart, 4, BRICK);
        b.fill(7, yStart, 4, 9, yStart, 4, BRICK);
        b.fill(1, yStart, 6, 3, yStart, 6, BRICK);
        b.fill(7, yStart, 6, 9, yStart, 6, BRICK);
        b.masonry(5, yStart, 1, 5, yStart, 4);
        b.masonry(5, yStart, 6, 5, yStart, 9);
        b.masonry(1, yStart, 5, 4, yStart, 5);
        b.masonry(6, yStart, 5, 9, yStart, 5);
        b.masonry(1, yStart, 1, 3, yStart, 1);
        b.masonry(7, yStart, 1, 9, yStart, 1);
        b.masonry(1, yStart, 2, 1, yStart, 3);
        b.masonry(9, yStart, 2, 9, yStart, 3);
        b.masonry(1, yStart, 9, 3, yStart, 9);
        b.masonry(7, yStart, 9, 9, yStart, 9);
        b.masonry(1, yStart, 7, 1, yStart, 8);
        b.masonry(9, yStart, 7, 9, yStart, 8);
        b.fill(4, ceilingLevel, 1, 4, ceilingLevel, 4, BRICK);
        b.fill(6, ceilingLevel, 1, 6, ceilingLevel, 4, BRICK);
        b.fill(4, ceilingLevel, 6, 4, ceilingLevel, 9, BRICK);
        b.fill(6, ceilingLevel, 6, 6, ceilingLevel, 9, BRICK);
        b.fill(1, ceilingLevel, 4, 3, ceilingLevel, 4, BRICK);
        b.fill(7, ceilingLevel, 4, 9, ceilingLevel, 4, BRICK);
        b.fill(1, ceilingLevel, 6, 3, ceilingLevel, 6, BRICK);
        b.fill(7, ceilingLevel, 6, 9, ceilingLevel, 6, BRICK);
        b.fill(0, ceilingLevel, 0, 10, ceilingLevel, 0, BRICK);
        b.fill(0, ceilingLevel, 10, 10, ceilingLevel, 10, BRICK);
        b.fill(1, ceilingLevel, 0, 9, ceilingLevel, 0, BRICK);
        b.fill(1, ceilingLevel, 10, 9, ceilingLevel, 10, BRICK);
        b.masonry(5, ceilingLevel, 1, 5, ceilingLevel, 4);
        b.masonry(5, ceilingLevel, 6, 5, ceilingLevel, 9);
        b.masonry(1, ceilingLevel, 5, 4, ceilingLevel, 5);
        b.masonry(6, ceilingLevel, 5, 9, ceilingLevel, 5);
        b.masonry(1, ceilingLevel, 1, 3, ceilingLevel, 3);
        b.masonry(7, ceilingLevel, 1, 9, ceilingLevel, 3);
        b.masonry(1, ceilingLevel, 7, 3, ceilingLevel, 9);
        b.masonry(7, ceilingLevel, 7, 9, ceilingLevel, 9);
        b.place(b.valuable(), 5, ceilingLevel, 5);
        b.fill(0, yStart + 1, 0, 0, yStart + 4, 0, BRICK);
        b.fill(10, yStart + 1, 0, 10, yStart + 4, 0, BRICK);
        b.fill(0, yStart + 1, 10, 0, yStart + 4, 10, BRICK);
        b.fill(10, yStart + 1, 10, 10, yStart + 4, 10, BRICK);
        b.masonry(1, yStart + 1, 0, 2, yStart + 4, 0);
        b.masonry(8, yStart + 1, 0, 9, yStart + 4, 0);
        b.masonry(1, yStart + 1, 10, 2, yStart + 4, 10);
        b.masonry(8, yStart + 1, 10, 9, yStart + 4, 10);
        b.masonry(0, yStart + 1, 1, 0, yStart + 4, 2);
        b.masonry(0, yStart + 1, 8, 0, yStart + 4, 9);
        b.masonry(10, yStart + 1, 1, 10, yStart + 4, 2);
        b.masonry(10, yStart + 1, 8, 10, yStart + 4, 9);
        b.fill(3, yStart + 1, 0, 7, yStart + 4, 0, BRICK);
        b.fill(3, yStart + 1, 10, 7, yStart + 4, 10, BRICK);
        b.fill(0, yStart + 1, 3, 0, yStart + 4, 7, BRICK);
        b.fill(10, yStart + 1, 3, 10, yStart + 4, 7, BRICK);
        b.masonry(4, yStart + 1, 10, 6, yStart + 3, 10);
        b.masonry(0, yStart + 1, 4, 0, yStart + 3, 6);
        b.masonry(10, yStart + 1, 4, 10, yStart + 3, 6);
        b.fill(4, yStart + 1, 0, 6, yStart + 3, 0, AIR);
        b.spawner(5, yStart, 5, getCreeper());
        b.statue(5, yStart + 1, 5, b.forward().getOpposite());
        b.fill(1, 1, 1, 9, 2, 9, BLIGHTWATER);
    }

    private static EntityType<?> getCreeper() {
        return BuiltInRegistries.ENTITY_TYPE
                .get(WitheredLandsCompatibility.CREEPER_CAVE)
                .<EntityType<?>>map(Holder::value)
                .orElse(EntityTypes.CREEPER);
    }

}
