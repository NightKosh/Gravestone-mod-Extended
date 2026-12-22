package nightkosh.gravestone_extended.structures.catacombs.dimension;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.TripWireHookBlock;

import static nightkosh.gravestone_extended.structures.catacombs.dimension.RoomBuilder.AIR;
import static nightkosh.gravestone_extended.structures.catacombs.dimension.RoomBuilder.BRICK;
import static nightkosh.gravestone_extended.structures.catacombs.dimension.RoomBuilder.NIGHT_STONE;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
final class TrapCorridor {
    private TrapCorridor() {
    }

    static void build(RoomBuilder b) {
        b.fill(2, 1, 0, 4, 3, 3, AIR);
        b.masonry(1, 0, 1, 5, 0, 3);
        b.fill(1, 0, 0, 5, 0, 0, NIGHT_STONE);
        b.fill(1, 4, 0, 5, 4, 3, BRICK);
        b.masonry(1, 1, 1, 1, 3, 3);
        b.masonry(5, 1, 1, 5, 3, 3);
        b.masonry(1, 0, 4, 5, 4, 4);
        b.fill(1, 1, 0, 1, 3, 0, BRICK);
        b.fill(5, 1, 0, 5, 3, 0, BRICK);
        b.place(Blocks.STONE_BRICKS.defaultBlockState(), 0, 1, 2);
        b.place(Blocks.STONE_BRICKS.defaultBlockState(), 6, 1, 2);
        var hook = Blocks.TRIPWIRE_HOOK.defaultBlockState();
        var dispenser = Blocks.DISPENSER.defaultBlockState();
        var towardRight = b.right();
        var towardLeft = towardRight.getOpposite();
        b.place(dispenser.setValue(DispenserBlock.FACING, towardRight), 0, 2, 2);
        b.place(dispenser.setValue(DispenserBlock.FACING, towardLeft), 6, 2, 2);
        b.place(AIR, 1, 2, 2);
        b.place(AIR, 5, 2, 2);
        b.place(hook.setValue(TripWireHookBlock.FACING, towardRight), 1, 1, 2);
        b.place(hook.setValue(TripWireHookBlock.FACING, towardLeft), 5, 1, 2);
        b.fill(2, 1, 2, 4, 1, 2, Blocks.TRIPWIRE.defaultBlockState());
        b.webs(2, 1, 0, 4, 3, 3);
        // TODO Supply the dispensers when restoring trap contents.
    }
}
