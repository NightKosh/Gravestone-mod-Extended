package nightkosh.gravestone_extended.structures.catacombs.dimension;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.properties.Half;
import nightkosh.gravestone_extended.core.GSEBlocks;

import static nightkosh.gravestone_extended.structures.catacombs.dimension.RoomBuilder.AIR;
import static nightkosh.gravestone_extended.structures.catacombs.dimension.RoomBuilder.BRICK;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public final class Stairs {
    private static final int FLIGHT_LENGTH = 4;

    public static void build(RoomBuilder b, Room room) {
        var type = room.type();
        int top = type.height - 1;
        var stairs = Blocks.NETHER_BRICK_STAIRS
                .defaultBlockState()
                .setValue(StairBlock.FACING, room.forward().getOpposite());
        var material = (room.level() < RoomBuilder.BONE_LEVEL) ?
                Blocks.STONE_BRICK_STAIRS :
                GSEBlocks.BONE_STAIRS.get();
        var arch = material.defaultBlockState()
                .setValue(StairBlock.FACING, room.forward())
                .setValue(StairBlock.HALF, Half.TOP);
        int shiftY;
        int shiftZ;
        b.fill(0, top, 0, 4, top, 0, BRICK);

        for (int i = 0; i < type.belowFloor / FLIGHT_LENGTH; i++) {
            shiftZ = i * FLIGHT_LENGTH;
            shiftY = top - shiftZ;
            b.fill(1, shiftY - 4, shiftZ, 3, shiftY - 1, shiftZ + 1, AIR);
            b.fill(1, shiftY - 5, shiftZ + 1, 3, shiftY - 2, shiftZ + 2, AIR);
            b.fill(1, shiftY - 6, shiftZ + 2, 3, shiftY - 3, shiftZ + 3, AIR);
            b.fill(1, shiftY - 7, shiftZ + 3, 3, shiftY - 4, shiftZ + 4, AIR);
            // wall
            b.fill(0, shiftY - 4, shiftZ, 0, shiftY, shiftZ, BRICK);
            b.fill(4, shiftY - 4, shiftZ, 4, shiftY, shiftZ, BRICK);
            b.masonry(0, shiftY - 5, shiftZ + 1, 0, shiftY - 1, shiftZ + 1);
            b.masonry(4, shiftY - 5, shiftZ + 1, 4, shiftY - 1, shiftZ + 1);
            b.masonry(0, shiftY - 6, shiftZ + 2, 0, shiftY - 2, shiftZ + 2);
            b.masonry(4, shiftY - 6, shiftZ + 2, 4, shiftY - 2, shiftZ + 2);
            b.masonry(0, shiftY - 7, shiftZ + 3, 0, shiftY - 3, shiftZ + 3);
            b.masonry(4, shiftY - 7, shiftZ + 3, 4, shiftY - 3, shiftZ + 3);
            // stairs
            b.fill(1, shiftY - 4, shiftZ, 3, shiftY - 4, shiftZ, stairs);
            b.fill(1, shiftY - 5, shiftZ + 1, 3, shiftY - 5, shiftZ + 1, stairs);
            b.fill(1, shiftY - 6, shiftZ + 2, 3, shiftY - 6, shiftZ + 2, stairs);
            b.fill(1, shiftY - 7, shiftZ + 3, 3, shiftY - 7, shiftZ + 3, stairs);
            // top stairs
            b.fill(1, shiftY - 1, shiftZ + 1, 3, shiftY - 1, shiftZ + 1, arch);
            b.fill(1, shiftY - 2, shiftZ + 2, 3, shiftY - 2, shiftZ + 2, arch);
            b.fill(1, shiftY - 3, shiftZ + 3, 3, shiftY - 3, shiftZ + 3, arch);
            b.fill(1, shiftY - 4, shiftZ + 4, 3, shiftY - 4, shiftZ + 4, arch);
            // web
            b.webs(1, shiftY - 3, shiftZ, 1, shiftY - 3, shiftZ);
            b.webs(3, shiftY - 3, shiftZ + 1, 3, shiftY - 3, shiftZ + 1);
            b.webs(1, shiftY - 5, shiftZ + 2, 1, shiftY - 5, shiftZ + 2);
            b.webs(3, shiftY - 5, shiftZ + 3, 3, shiftY - 5, shiftZ + 3);
        }
        // end
        int end = type.length - 2;
        b.masonry(0, 0, end, 0, 4, end);
        b.masonry(4, 0, end, 4, 4, end);
        b.masonry(0, 0, end + 1, 4, 4, end + 1);
        b.fill(0, 0, end, 4, 0, end, BRICK);
    }

}
