package nightkosh.gravestone_extended.structures.catacombs.surface;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.PositionalRandomFactory;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import nightkosh.gravestone_extended.structures.catacombs.CatacombsPiece;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
final class Fence {
    private static final int LAST = GraveYard.SIZE - 1;
    private static final int HEIGHT = 4;
    private static final int POST_INTERVAL = 4;
    private static final int GATE_WIDTH = 6;
    private static final int GATE_START = (GraveYard.SIZE - GATE_WIDTH) / 2;
    private static final BlockState SLAB = Blocks.STONE_BRICK_SLAB.defaultBlockState();

    private Fence() {
    }

    static void build(WorldGenLevel level, BoundingBox bounds, BoundingBox yard, Direction entrance,
                      PositionalRandomFactory random) {
        for (var side : Direction.Plane.HORIZONTAL) {
            var first = new BlockPos(yard.minX(), 0, yard.minZ());
            if (side.getAxisDirection() == Direction.AxisDirection.POSITIVE) {
                first = first.relative(side, LAST);
            }
            var across = Direction.get(Direction.AxisDirection.POSITIVE, side.getClockWise()
                    .getAxis());
            var bars = Blocks.IRON_BARS.defaultBlockState()
                    .setValue(IronBarsBlock.PROPERTY_BY_DIRECTION.get(across), true)
                    .setValue(IronBarsBlock.PROPERTY_BY_DIRECTION.get(across.getOpposite()), true);
            // North and south own the corner posts.
            int inset = side.getAxis() == Direction.Axis.Z
                    ? 0
                    : 1;
            for (int i = inset; i <= LAST - inset; i++) {
                var at = first.relative(across, i);
                if (!bounds.intersects(at.getX(), at.getZ(), at.getX(), at.getZ())) {
                    continue;
                }
                if (side == entrance && i >= GATE_START && i < GATE_START + GATE_WIDTH) {
                    if (i == GATE_START) {
                        gate(level, at, across, random, bars);
                    }
                } else {
                    int edge = Math.min(i, LAST - i);
                    boolean post = edge == 0 || (GATE_START - edge) % POST_INTERVAL == 0;
                    var base = GraveYard.surface(level, at.getX(), at.getZ());
                    if (dry(level, base) && level.isInsideBuildHeight(base.above(HEIGHT - 1))) {
                        for (int y = 0; y < HEIGHT; y++) {
                            var pos = base.above(y);
                            var state = post
                                    ? CatacombsPiece.stoneBrick(random.at(pos))
                                    : bars;
                            level.setBlock(pos, state, Block.UPDATE_CLIENTS);
                        }
                    }
                }
            }
        }
    }

    private static boolean dry(WorldGenLevel level, BlockPos pos) {
        return pos.getY() > level.getMinY() && level.getFluidState(pos.below())
                .isEmpty() && level.getFluidState(pos)
                .isEmpty();
    }

    // The six central columns share one chunk because the mausoleum is centred on its chunk.
    private static void gate(WorldGenLevel level, BlockPos start, Direction across,
                             PositionalRandomFactory random, BlockState bars) {
        int total = 0;
        for (int i = 0; i < GATE_WIDTH; i++) {
            var at = start.relative(across, i);
            var base = GraveYard.surface(level, at.getX(), at.getZ());
            if (!dry(level, base)) {
                return;
            }
            total += base.getY();
        }
        var origin = start.atY(Math.floorDiv(total, GATE_WIDTH));
        if (!level.isInsideBuildHeight(origin.above(HEIGHT + 1))) {
            return;
        }
        for (int i = 0; i < GATE_WIDTH; i++) {
            var base = origin.relative(across, i);
            int edge = Math.min(i, GATE_WIDTH - 1 - i);
            if (edge == 0) {
                for (int y = 0; y < HEIGHT; y++) {
                    var pos = base.above(y);
                    level.setBlock(pos, CatacombsPiece.stoneBrick(random.at(pos)), Block.UPDATE_CLIENTS);
                }
                level.setBlock(base.above(HEIGHT), SLAB, Block.UPDATE_CLIENTS);
            } else if (edge == 1) {
                for (int y = 0; y < HEIGHT; y++) {
                    level.setBlock(base.above(y), bars, Block.UPDATE_CLIENTS);
                }
                var cap = base.above(HEIGHT);
                level.setBlock(cap, CatacombsPiece.stoneBrick(random.at(cap)), Block.UPDATE_CLIENTS);
            } else {
                level.setBlock(base.above(HEIGHT - 1), bars, Block.UPDATE_CLIENTS);
                level.setBlock(base.above(HEIGHT), bars, Block.UPDATE_CLIENTS);
                level.setBlock(base.above(HEIGHT + 1), SLAB, Block.UPDATE_CLIENTS);
            }
        }
    }
}
