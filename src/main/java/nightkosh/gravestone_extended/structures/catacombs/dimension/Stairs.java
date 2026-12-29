package nightkosh.gravestone_extended.structures.catacombs.dimension;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.properties.Half;
import nightkosh.gravestone_extended.core.GSEBlocks;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public final class Stairs {
    private static final int FLIGHT_LENGTH = 4;

    public static void build(RoomBuilder builder, Room room) {
        var type = room.type();
        int radius = type.width / 2;
        int ceiling = type.height - type.belowFloor - 1;
        var step = Blocks.NETHER_BRICK_STAIRS
                .defaultBlockState()
                .setValue(StairBlock.FACING, room.forward().getOpposite());
        var material = (room.level() < RoomBuilder.BONE_LEVEL) ?
                Blocks.STONE_BRICK_STAIRS :
                GSEBlocks.BONE_STAIRS.get();
        var arch = material.defaultBlockState()
                .setValue(StairBlock.FACING, room.forward())
                .setValue(StairBlock.HALF, Half.TOP);
        for (int z = 0; z < type.length; z++) {
            int floor = -z;
            for (int x = -radius; x <= radius; x++) {
                if (Math.abs(x) == radius) {
                    for (int y = 0; y <= ceiling; y++) {
                        builder.set(
                                x, floor + y, z,
                                (z % FLIGHT_LENGTH == 0) ?
                                        RoomBuilder.BRICK :
                                        builder.masonry());
                    }
                } else {
                    builder.set(
                            x, floor, z,
                            (z == type.belowFloor) ?
                                    RoomBuilder.BRICK :
                                    step);
                    for (int y = 1; y <= RoomBuilder.DOOR_HEIGHT; y++) {
                        builder.set(x, floor + y, z, RoomBuilder.AIR);
                    }
                    builder.set(x, floor + ceiling, z, arch);
                }
            }
        }
    }

}
