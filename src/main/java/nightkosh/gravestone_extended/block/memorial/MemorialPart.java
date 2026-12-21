package nightkosh.gravestone_extended.block.memorial;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Locale;
import java.util.Map;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public enum MemorialPart implements StringRepresentable {
    NORTH(0, 0, -1, 0, 0, 0, 16, 6, 16),
    SOUTH(0, 0, 1, 0, 0, 0, 16, 6, 16),
    WEST(-1, 0, 0, 0, 0, 0, 16, 6, 16),
    EAST(1, 0, 0, 0, 0, 0, 16, 6, 16),
    NW(-1, 0, -1, 0, 0, 0, 16, 6, 16),
    NE(1, 0, -1, 0, 0, 0, 16, 6, 16),
    SW(-1, 0, 1, 0, 0, 0, 16, 6, 16),
    SE(1, 0, 1, 0, 0, 0, 16, 6, 16),
    SHAFT(1, 10, 16),
    MIDDLE(2, 10, 16),
    CROSS(3, Shapes.or(Block.box(3, 0, 3, 13, 16, 13), Block.box(0, 2, 3, 16, 12, 13))),
    TOP(4, 10, 15),
    LEFT(-1, 3, 0, 0, 2, 3, 16, 12, 13),
    RIGHT(1, 3, 0, 0, 2, 3, 16, 12, 13),
    OBELISK(3, 8, 16),
    TIP(4, 6, 15),
    CELTIC_CROSS(1, 0, 0, 5, 16, 16, 11),
    CELTIC_TOP(2, 8, 14),
    STEVE(1, Shapes.or(Block.box(4, 0, 6, 12, 12, 10), Block.box(0, 12, 6, 16, 16, 10))),
    VILLAGER(1, 2, 0, 2, 14, 16, 12),
    ANGEL(1, 1, 0, 2, 15, 16, 15),
    HEAD(2, Shapes.or(Block.box(0, 0, 6, 16, 8, 10), Block.box(4, 8, 4, 12, 16, 12))),
    VILLAGER_HEAD(2, Shapes.or(Block.box(2, 0, 3, 14, 6, 11), Block.box(4, 6, 4, 12, 16, 12))),
    ANGEL_HEAD(2, Shapes.or(Block.box(1, 0, 1, 15, 7, 13), Block.box(4, 7, 2, 12, 16, 12))),
    CREEPER(1, 8, 16),
    CREEPER_HEAD(2, 8, 10),
    DOG(1, 10, 10),
    CAT(1, 8, 8);

    private final BlockPos offset;
    private final Map<Direction, VoxelShape> shapes;

    MemorialPart(int y, VoxelShape shape) {
        offset = new BlockPos(0, y, 0);
        shapes = Shapes.rotateHorizontal(shape);
    }

    MemorialPart(int y, int width, int height) {
        this(y, 8 - width / 2, 0, 8 - width / 2, 8 + width / 2, height, 8 + width / 2);
    }

    MemorialPart(int y, int x1, int y1, int z1, int x2, int y2, int z2) {
        this(0, y, 0, x1, y1, z1, x2, y2, z2);
    }

    MemorialPart(int x, int y, int z, int x1, int y1, int z1, int x2, int y2, int z2) {
        offset = new BlockPos(x, y, z);
        var shape = Block.box(x1, y1, z1, x2, y2, z2);
        if (y == 0) {
            // The second step of the large foundation extends halfway into each adjacent cell.
            shape = Shapes.or(shape, Block.box(Math.max(0, -8 - x * 16), 6, Math.max(0, -8 - z * 16),
                    Math.min(16, 24 - x * 16), 12, Math.min(16, 24 - z * 16)));
        }
        shapes = Shapes.rotateHorizontal(shape);
    }

    public BlockPos offset(Direction facing) {
        return BlockPos.ZERO.relative(facing, -offset.getZ())
                .relative(facing.getClockWise(), offset.getX())
                .above(offset.getY());
    }

    public VoxelShape shape(Direction facing) {
        return shapes.get(facing);
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }
}
