package nightkosh.gravestone_extended.structures.catacombs.dimension;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TripWireHookBlock;

import static nightkosh.gravestone_extended.structures.catacombs.dimension.RoomBuilder.*;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public final class CorridorTrap {

    public static void build(RoomBuilder b) {
        b.fill(2, 1, 0, 4, 3, 3, AIR);
        // floor
        b.masonry(1, 0, 1, 5, 0, 3);
        b.fill(1, 0, 0, 5, 0, 0, NIGHT_STONE);
        // ceiling
        b.fill(1, 4, 0, 5, 4, 3, BRICK);
        // walls
        b.masonry(1, 1, 1, 1, 3, 3);
        b.masonry(5, 1, 1, 5, 3, 3);
        b.fill(1, 1, 0, 1, 3, 0, BRICK);
        b.fill(5, 1, 0, 5, 3, 0, BRICK);
        b.place(AIR, 1, 2, 2);
        b.place(AIR, 5, 2, 2);
        b.place(b.masonry(), 0, 1, 2);
        b.place(b.masonry(), 6, 1, 2);
        // end
        b.masonry(1, 0, 4, 5, 4, 4);
        // dispencer
        var towardRight = b.right();
        var towardLeft = towardRight.getOpposite();
        b.dispenser(0, 2, 2, towardRight);
        b.dispenser(6, 2, 2, towardLeft);
        // tripwire
        b.place(TRIPWIRE_HOOK.setValue(TripWireHookBlock.FACING, towardRight), 1, 1, 2);
        b.place(TRIPWIRE_HOOK.setValue(TripWireHookBlock.FACING, towardLeft), 5, 1, 2);
        b.fill(2, 1, 2, 4, 1, 2, Blocks.TRIPWIRE.defaultBlockState());

        b.webs(2, 1, 0, 4, 3, 3);
    }

}
