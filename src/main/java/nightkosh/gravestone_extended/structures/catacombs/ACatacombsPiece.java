package nightkosh.gravestone_extended.structures.catacombs;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.ScatteredFeaturePiece;
import net.minecraft.world.level.WorldGenLevel;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public abstract class ACatacombsPiece extends ScatteredFeaturePiece {
    protected static final BlockState NETHER_BRICK = Blocks.NETHER_BRICKS.defaultBlockState();
    protected static final BlockState NETHERBRICK_SLAB_BOTTOM = Blocks.NETHER_BRICK_SLAB.defaultBlockState();
    protected static final BlockState NETHERBRICK_SLAB_TOP = NETHERBRICK_SLAB_BOTTOM.setValue(SlabBlock.TYPE, SlabType.TOP);

    protected ACatacombsPiece(StructurePieceType type, BoundingBox box, int width, int depth, Direction direction) {
        super(type, box.minX(), box.minY(), box.minZ(), width, box.getYSpan(), depth, direction);
    }

    protected ACatacombsPiece(StructurePieceType type, CompoundTag tag) {
        super(type, tag);
    }

    protected void webs(WorldGenLevel level, BoundingBox bounds, RandomSource random,
                        int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    maybeGenerateBlock(level, bounds, random, ACatacombsBaseComponent.WEB_GENERATION_CHANCE,
                            x, y, z, Blocks.COBWEB.defaultBlockState());
                }
            }
        }
    }

    protected void fill(WorldGenLevel level, BoundingBox bounds, int x, int y, int z,
                      int endX, int endY, int endZ, BlockState state) {
        generateBox(level, bounds, x, y, z, endX, endY, endZ, state, state, false);
    }

    public static BlockState stoneBrick(RandomSource random) {
        float roll = random.nextFloat();
        if (roll < StoneBricks.CRACKED) {
            return Blocks.CRACKED_STONE_BRICKS.defaultBlockState();
        } else if (roll < StoneBricks.MOSSY) {
            return Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
        } else if (roll < StoneBricks.INFESTED) {
            return Blocks.INFESTED_STONE_BRICKS.defaultBlockState();
        }
        return Blocks.STONE_BRICKS.defaultBlockState();
    }

    protected static final class StoneBricks extends BlockSelector {
        public StoneBricks() {
        }

        // Original cumulative probabilities for the upper levels.
        private static final float CRACKED = 0.20F;
        private static final float MOSSY = 0.40F;
        private static final float INFESTED = 0.45F;

        @Override
        public void next(RandomSource random, int x, int y, int z, boolean edge) {
            next = stoneBrick(random);
        }
    }

}
