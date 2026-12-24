package nightkosh.gravestone_extended.structures.catacombs.surface;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.PositionalRandomFactory;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import nightkosh.gravestone_extended.core.GSEFeatures;
import nightkosh.gravestone_extended.worldgen.SingleGraveFeature;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public final class GraveYard extends StructurePiece {
    static final int SIZE = 90;
    private static final int MARGIN = (SIZE - CatacombsStructure.SIZE) / 2;
    private static final int PLOT = 12;
    private static final int SPACING = 2;
    private static final double GRAVE_CHANCE = 0.4;
    private static final double BUSH_CHANCE = 0.05;
    // Legacy plot origins relative to the north-west corner of the mausoleum.
    private static final int[] OFFSETS = {-36, -24, -12, 15, 27, 39};
    private static final int CENTRAL_ROW = 2;

    GraveYard(int x, int floor, int z, Direction direction) {
        super(GSEFeatures.CATACOMBS_GRAVEYARD.get(), 0, makeBoundingBox(x - MARGIN, floor, z - MARGIN,
                direction, SIZE, 1, SIZE));
        setOrientation(direction);
    }

    public GraveYard(CompoundTag tag) {
        super(GSEFeatures.CATACOMBS_GRAVEYARD.get(), tag);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        // The base class saves the footprint and orientation.
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager manager, ChunkGenerator generator,
                            RandomSource random, BoundingBox bounds, ChunkPos chunk, BlockPos reference) {
        build(level, bounds);
    }

    void build(WorldGenLevel level, BoundingBox bounds) {
        var random = RandomSource.create(level.getSeed())
                .forkPositional();
        int x = boundingBox.minX() + MARGIN;
        int z = boundingBox.minZ() + MARGIN;
        var direction = getOrientation();
        for (int dx : OFFSETS) {
            for (int dz : OFFSETS) {
                plot(level, bounds, random, x + dx, z + dz, direction);
            }
        }
        // Only the plot immediately in front of the mausoleum is omitted.
        for (int offset : OFFSETS) {
            if (Math.abs(offset) >= 2 * PLOT) {
                plot(level, bounds, random, x + offset, z + CENTRAL_ROW, direction);
                plot(level, bounds, random, x + CENTRAL_ROW, z + offset, direction);
            }
        }
        // The original north and west layouts have asymmetric offsets.
        if (direction != Direction.EAST) {
            int west = direction == Direction.WEST
                    ? -11
                    : -12;
            plot(level, bounds, random, x + west, z + CENTRAL_ROW, direction);
        }
        if (direction != Direction.WEST) {
            plot(level, bounds, random, x + 15, z + CENTRAL_ROW, direction);
        }
        if (direction != Direction.SOUTH) {
            int north = direction == Direction.NORTH
                    ? -13
                    : -12;
            plot(level, bounds, random, x + CENTRAL_ROW, z + north, direction);
        }
        if (direction != Direction.NORTH) {
            plot(level, bounds, random, x + CENTRAL_ROW, z + 15, direction);
        }
        Fence.build(level, bounds, boundingBox, direction.getOpposite(), random);
    }

    private void plot(WorldGenLevel level, BoundingBox bounds, PositionalRandomFactory random,
                             int x, int z, Direction direction) {
        if (!bounds.intersects(x, z, x + PLOT - 1, z + PLOT - 1)) {
            return;
        }
        var across = Direction.get(Direction.AxisDirection.POSITIVE, direction.getClockWise()
                .getAxis());
        // Use the same anchor across all chunks of this plot, even on uneven terrain.
        var center = new BlockPos(x + PLOT / 2, boundingBox.minY(), z + PLOT / 2);
        var first = new BlockPos(x, 0, z);
        if (direction.getAxisDirection() == Direction.AxisDirection.NEGATIVE) {
            first = first.relative(direction.getOpposite(), PLOT - 1);
        }
        for (int u = 0; u < PLOT; u += SPACING) {
            var row = first.relative(across, u);
            for (int v = 0; v < PLOT; v += SPACING) {
                var cell = row.relative(direction, v);
                decorate(level, bounds, random, cell, direction.getOpposite(), true, center);
                decorate(level, bounds, random, cell.relative(direction)
                        .relative(across), direction.getOpposite(), false, center);
            }
        }
    }

    private static void decorate(WorldGenLevel level, BoundingBox bounds, PositionalRandomFactory random,
                                 BlockPos cell, Direction facing, boolean grave, BlockPos center) {
        int x = cell.getX();
        int z = cell.getZ();
        if (!bounds.intersects(x, z, x, z)) {
            return;
        }
        var roll = random.at(cell);
        double chance = grave
                ? GRAVE_CHANCE
                : BUSH_CHANCE;
        if (roll.nextDouble() < chance) {
            var pos = surface(level, x, z);
            if (level.isInsideBuildHeight(pos) && level.ensureCanWrite(pos)) {
                if (grave) {
                    SingleGraveFeature.placeGraveyardGrave(level, pos, facing, roll, center);
                } else {
                    var bush = Blocks.DEAD_BUSH.defaultBlockState();
                    if (level.isEmptyBlock(pos) && bush.canSurvive(level, pos)) {
                        level.setBlock(pos, bush, Block.UPDATE_CLIENTS);
                    }
                }
            }
        }
    }

    static BlockPos surface(WorldGenLevel level, int x, int z) {
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        var pos = new BlockPos(x, y, z);
        while (pos.getY() > level.getMinY() && level.getBlockState(pos.below())
                .is(BlockTags.LOGS)) {
            pos = pos.below();
        }
        return pos;
    }
}
