package nightkosh.gravestone_extended.block.memorial;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.BooleanOp;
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
public enum EMemorialPart implements StringRepresentable {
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
    OBELISK_NORTH(0, -1),
    OBELISK_SOUTH(0, 1),
    OBELISK_WEST(-1, 0),
    OBELISK_EAST(1, 0),
    OBELISK_NW(-1, -1),
    OBELISK_NE(1, -1),
    OBELISK_SW(-1, 1),
    OBELISK_SE(1, 1),
    OBELISK_SHAFT(1, Shapes.block()),
    OBELISK_MIDDLE(2, obeliskTier(2, 0, 3)),
    OBELISK(3, Shapes.or(obeliskTier(2, 0, 2), obeliskTier(1, 2, 3))),
    TIP(4, obeliskTier(1, 0, 3)),
    CELTIC_CROSS(0, 1, CelticCross.SHAPE),
    CELTIC_TOP(0, 2, CelticCross.SHAPE),
    CELTIC_TIP(0, 3, CelticCross.SHAPE),
    CELTIC_LOWER_LEFT(-1, 1, CelticCross.SHAPE),
    CELTIC_LOWER_RIGHT(1, 1, CelticCross.SHAPE),
    CELTIC_LEFT(-1, 2, CelticCross.SHAPE),
    CELTIC_RIGHT(1, 2, CelticCross.SHAPE),
    CELTIC_UPPER_LEFT(-1, 3, CelticCross.SHAPE),
    CELTIC_UPPER_RIGHT(1, 3, CelticCross.SHAPE),
    STEVE(1, Shapes.or(Block.box(4, 0, 6, 12, 12, 10), Block.box(0, 12, 6, 16, 16, 10))),
    VILLAGER(1, Shapes.or(
            Block.box(4.24, 0, 6.12, 11.76, 5.18, 9.88),
            Block.box(3.76, 5.18, 4.71, 12.24, 16, 11.29),
            Block.box(0.47, 14.35, 3.25, 15.53, 16, 5.75))),
    ANGEL(1, Shapes.or(
            Block.box(5, 0, 8, 11, 11, 11),
            Block.box(4, 11, 7.5, 12, 16, 11.5))),
    HEAD(2, Shapes.or(Block.box(0, 0, 6, 16, 8, 10), Block.box(4, 8, 4, 12, 16, 12))),
    VILLAGER_HEAD(2, Shapes.or(
            Block.box(3.76, 0, 4.71, 12.24, 6.59, 11.29),
            Block.box(0.47, 0, 1.83, 15.53, 3.67, 7.15),
            Block.box(0.47, 3.67, 4.4, 15.53, 6.43, 9.72),
            Block.box(4.24, 6.59, 4.24, 11.76, 16, 11.76),
            Block.box(7.06, 5.65, 2.35, 8.94, 9.41, 4.24))),
    ANGEL_HEAD(2, Shapes.or(
            Block.box(1, 0, 3.5, 15, 7, 11.5),
            Block.box(4, 7, 3, 12, 12, 11),
            Block.box(4, 12, 6, 12, 16, 12),
            Block.box(0, 0, 7, 3, 6, 16),
            Block.box(13, 0, 7, 16, 6, 16),
            Block.box(2, 5, 10, 6, 10, 16),
            Block.box(10, 5, 10, 14, 10, 16))),
    ANGEL_LEFT(-1, 2, 0, 14, 0, 3, 16, 6, 9),
    ANGEL_RIGHT(1, 2, 0, 0, 0, 3, 2, 6, 9),
    ANGEL_LEFT_TIP(-1, 1, 0, 14, 15, 7, 16, 16, 16),
    ANGEL_RIGHT_TIP(1, 1, 0, 0, 15, 7, 2, 16, 16),
    ANGEL_BACK(0, 2, 1, Shapes.or(
            Block.box(0, 0, 0, 4, 9, 3),
            Block.box(12, 0, 0, 16, 9, 3))),
    CREEPER(1, 8, 16),
    CREEPER_HEAD(2, 8, 10),
    DOG(1, Shapes.or(
            Block.box(5.65, 0, 3, 10.35, 4, 6.6),
            Block.box(5.65, 0, 7.1, 10.35, 1.84, 14.46),
            Block.box(5.24, 1.84, 9, 10.76, 3.5, 14.5),
            Block.box(5.24, 3.5, 7, 10.76, 6, 15.75),
            Block.box(5.24, 6, 7, 10.76, 8.5, 13.5),
            Block.box(5.65, 4, 4.75, 10.35, 7, 8),
            Block.box(4.32, 6.5, 4.5, 11.68, 10, 11),
            Block.box(4.32, 10, 5.5, 11.68, 13, 11.5),
            Block.box(5.24, 12.04, 2.94, 10.76, 16, 6.62),
            Block.box(6.62, 12.04, 0.18, 9.38, 14.8, 2.94),
            Block.box(8, 0.6, 13.75, 12, 3, 15.59),
            Block.box(12, 0, 13.75, 15.6, 2.5, 15.59))),
    DOG_HEAD(2, Shapes.or(
            Block.box(5.24, 0, 2.94, 10.76, 1.42, 6.62),
            Block.box(5.24, 1.42, 4.78, 7.08, 3, 5.7),
            Block.box(8.92, 1.42, 4.78, 10.76, 3, 5.7))),
    CAT(1, Shapes.or(
            Block.box(5.8, 0, 3.8, 10.2, 10.3, 7.5),
            Block.box(5.9, 0, 7, 10.1, 4, 13),
            Block.box(6, 4, 7, 10, 8, 11),
            Block.box(5.5, 10.3, 2, 10.5, 15.3, 7),
            Block.box(6.5, 10.3, 1, 9.5, 12.3, 2),
            Block.box(7.5, 0, 12, 8.5, 1, 14.5),
            Block.box(8.5, 0, 13.5, 12, 1, 14.5),
            Block.box(11, 0, 5, 12, 1, 13.5)));

    private final BlockPos offset;
    private final Map<Direction, VoxelShape> shapes;

    // Original Graves coordinates relative to the centre of the pedestal.
    static final class CelticCross {
        private static final double SCALE = 3.4;
        private static final VoxelShape SHAPE = Shapes.or(
                bar(-2, 0, 2, 1, 2),
                bar(-1.5, 1, 1.5, 2, 1.5),
                bar(-1, 2, 1, 8, 1),
                bar(-1, 13.8, 1, 17.8, 1),
                bar(-6.9, 9.9, -2.9, 11.9, 1),
                bar(2.9, 9.9, 6.9, 11.9, 1),
                bar(-1, 10, 1, 12, 1),
                bar(-0.5, 8, 0.5, 16, 0.5),
                bar(-4, 7.9, -3, 13.9, 0.5),
                bar(3, 7.9, 4, 13.9, 0.5),
                bar(-3, 10.5, 3, 11.5, 0.5),
                bar(-4, 6.9, 4, 7.9, 0.5),
                bar(-4, 13.9, 4, 14.9, 0.5));
        static final VoxelShape BASE = Shapes.join(SHAPE, Shapes.block(), BooleanOp.AND);

        private static VoxelShape bar(double left, double bottom, double right, double top, double halfDepth) {
            return Block.box(8 + left * SCALE, bottom * SCALE, 8 - halfDepth * SCALE,
                    8 + right * SCALE, top * SCALE, 8 + halfDepth * SCALE);
        }
    }

    EMemorialPart(int x, int y, VoxelShape model) {
        offset = new BlockPos(x, y, 0);
        var local = model.move(-x, -y, 0);
        shapes = Shapes.rotateHorizontal(Shapes.join(local, Shapes.block(), BooleanOp.AND));
    }

    // The 15-unit grave model spans five blocks, so three original units fit in one cell.
    private static VoxelShape obeliskTier(int width, int bottom, int top) {
        double scale = 16.0 / 3;
        double radius = width * scale / 2;
        return Block.box(8 - radius, bottom * scale, 8 - radius, 8 + radius, top * scale, 8 + radius);
    }

    EMemorialPart(int x, int z) {
        offset = new BlockPos(x, 0, z);
        var steps = Shapes.or(obeliskTier(5, 0, 1), obeliskTier(4, 1, 2));
        var local = steps.move(-x, 0, -z);
        shapes = Shapes.rotateHorizontal(Shapes.join(local, Shapes.block(), BooleanOp.AND));
    }

    EMemorialPart(int y, VoxelShape shape) {
        offset = new BlockPos(0, y, 0);
        shapes = Shapes.rotateHorizontal(shape);
    }

    EMemorialPart(int y, int width, int height) {
        this(y, 8 - width / 2, 0, 8 - width / 2, 8 + width / 2, height, 8 + width / 2);
    }

    EMemorialPart(int y, int x1, int y1, int z1, int x2, int y2, int z2) {
        this(0, y, 0, x1, y1, z1, x2, y2, z2);
    }

    EMemorialPart(int x, int y, int z, int x1, int y1, int z1, int x2, int y2, int z2) {
        offset = new BlockPos(x, y, z);
        var shape = Block.box(x1, y1, z1, x2, y2, z2);
        if (y == 0) {
            // The second step of the large foundation extends halfway into each adjacent cell.
            shape = Shapes.or(shape, Block.box(Math.max(0, -8 - x * 16), 6, Math.max(0, -8 - z * 16),
                    Math.min(16, 24 - x * 16), 12, Math.min(16, 24 - z * 16)));
        }
        shapes = Shapes.rotateHorizontal(shape);
    }

    EMemorialPart(int x, int y, int z, VoxelShape shape) {
        offset = new BlockPos(x, y, z);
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
