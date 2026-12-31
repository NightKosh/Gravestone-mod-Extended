package nightkosh.gravestone_extended.structures.catacombs.surface;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import nightkosh.gravestone_extended.core.GSEBlocks;
import nightkosh.gravestone_extended.core.GSEFeatures;
import nightkosh.gravestone_extended.structures.catacombs.ACatacombsPiece;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public final class CatacombsEntrance extends ACatacombsPiece {
    private static final int WIDTH = 4;
    private static final int FLIGHT = 3;
    private static final int MIN_FLIGHTS = 4;
    private static final int MAX_FLIGHTS = 7;
    private static final int LANDING = 3;
    private static final int HEADROOM = 3;
    private static final BlockState STEP = Blocks.NETHER_BRICK_STAIRS.defaultBlockState()
            .setValue(StairBlock.FACING, Direction.SOUTH);
    private static final BlockState CEILING = Blocks.STONE_BRICK_STAIRS.defaultBlockState()
            .setValue(StairBlock.FACING, Direction.NORTH)
            .setValue(StairBlock.HALF, Half.TOP);

    public static CatacombsEntrance create(BlockPos start, Direction direction, RandomSource random) {
        int drop = FLIGHT * random.nextIntBetweenInclusive(MIN_FLIGHTS, MAX_FLIGHTS);
        int depth = drop + LANDING;
        var box = BoundingBox.orientBox(
                start.getX(), start.getY(), start.getZ(),
                0, -drop, 0,
                WIDTH, drop + HEADROOM + 2, depth, direction);
        return new CatacombsEntrance(box, depth, direction);
    }

    private CatacombsEntrance(BoundingBox box, int depth, Direction direction) {
        super(GSEFeatures.CATACOMBS_ENTRANCE.get(), box, WIDTH, depth, direction);
    }

    public CatacombsEntrance(CompoundTag tag) {
        super(GSEFeatures.CATACOMBS_ENTRANCE.get(), tag);
    }

    public MausoleumPortal portalHall() {
        return MausoleumPortal.create(getWorldPos(0, 0, depth), getOrientation());
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager manager, ChunkGenerator generator,
                            RandomSource random, BoundingBox bounds, ChunkPos chunk, BlockPos reference) {
        int drop = depth - LANDING;
        var stoneBricks = new StoneBricks();
        for (int z = 0; z < drop; z += FLIGHT) {
            int y = drop - z;
            int wallTop = y + HEADROOM + (z == 0 ? 1 : 0);
            for (int side : new int[]{0, WIDTH - 1}) {
                fill(level, bounds, side, y, z, side, y + HEADROOM + 1, z, NETHER_BRICK);
                generateBox(level, bounds, side, y - 2, z + 1, side, wallTop, z + 2,
                        false, random, stoneBricks);
            }
            for (int i = 0; i < FLIGHT; i++) {
                int step = z + i;
                int floor = y - i;
                fill(level, bounds, 1, floor, step, 2, floor, step, STEP);
                generateAirBox(level, bounds, 1, floor + 1, step, 2, floor + HEADROOM, step);
                if (step > HEADROOM) {
                    fill(level, bounds, 1, floor + HEADROOM + 1, step, 2, floor + HEADROOM + 1, step, CEILING);
                }
            }
        }

        int end = depth - 1;
        fill(level, bounds, 0, 0, drop, 3, 0, end, GSEBlocks.NIGHT_STONE.get().defaultBlockState());
        generateAirBox(level, bounds, 1, 1, drop, 2, HEADROOM, end);
        for (int side : new int[]{0, WIDTH - 1}) {
            fill(level, bounds, side, 1, drop, side, HEADROOM + 1, drop, NETHER_BRICK);
            generateBox(level, bounds, side, 1, drop + 1, side, HEADROOM, end, false, random, stoneBricks);
        }
        fill(level, bounds, 1, HEADROOM + 1, drop, 2, HEADROOM + 1, drop, CEILING);
        fill(level, bounds, 0, HEADROOM + 1, drop + 1, 3, HEADROOM + 1, end, NETHER_BRICK);
        webs(level, bounds, random, 1, 1, drop, 2, HEADROOM, end);
    }

}
