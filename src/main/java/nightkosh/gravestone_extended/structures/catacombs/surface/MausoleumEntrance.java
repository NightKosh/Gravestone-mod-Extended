package nightkosh.gravestone_extended.structures.catacombs.surface;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.ScatteredFeaturePiece;
import nightkosh.gravestone_extended.core.GSEFeatures;
import net.minecraft.world.level.block.StairBlock;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public final class MausoleumEntrance extends ScatteredFeaturePiece {
    private static final int HEIGHT = 6;
    private static final BlockState NETHER_BRICK = Blocks.NETHER_BRICKS.defaultBlockState();
    private static final BlockState STAIRS = Blocks.NETHER_BRICK_STAIRS.defaultBlockState();

    public MausoleumEntrance(int x, int floor, int z, Direction direction) {
        super(GSEFeatures.MAUSOLEUM_ENTRANCE.get(), x, floor, z,
                CatacombsStructure.SIZE, HEIGHT, CatacombsStructure.SIZE, direction);
    }

    public MausoleumEntrance(CompoundTag tag) {
        super(GSEFeatures.MAUSOLEUM_ENTRANCE.get(), tag);
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager manager, ChunkGenerator generator,
                            RandomSource random, BoundingBox bounds, ChunkPos chunk, BlockPos reference) {
        generateAirBox(level, bounds, 0, 0, 6, 13, 5, 13);
        brazier(level, bounds, 4);
        brazier(level, bounds, 9);
    }

    private void brazier(WorldGenLevel level, BoundingBox bounds, int center) {
        int z = 9;
        placeBlock(level, Blocks.NETHERRACK.defaultBlockState(), center, 0, z, bounds);
        placeBlock(level, Blocks.FIRE.defaultBlockState(), center, 1, z, bounds);
        for (int x = center - 1; x <= center + 1; x++) {
            placeBlock(level, STAIRS.setValue(StairBlock.FACING, Direction.NORTH), x, 0, z - 1, bounds);
            placeBlock(level, STAIRS.setValue(StairBlock.FACING, Direction.SOUTH), x, 0, z + 1, bounds);
            for (int row = z - 1; row <= z + 1; row++) {
                fillColumnDown(level, NETHER_BRICK, x, -1, row, bounds);
            }
        }
        placeBlock(level, STAIRS.setValue(StairBlock.FACING, Direction.EAST), center - 1, 0, z, bounds);
        placeBlock(level, STAIRS.setValue(StairBlock.FACING, Direction.WEST), center + 1, 0, z, bounds);
    }

}
