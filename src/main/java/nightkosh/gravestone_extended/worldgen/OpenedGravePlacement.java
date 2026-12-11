package nightkosh.gravestone_extended.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import nightkosh.gravestone_extended.block.pile_of_bones.PileOfBones;
import nightkosh.gravestone_extended.core.GSEBlocks;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public final class OpenedGravePlacement {
    private static final int PIT_LENGTH = 2;
    // Relative to the gravestone block: bones at -2, air from -1 through +1.
    private static final int BONES_DEPTH = 2;
    private static final int CLEARANCE_HEIGHT = 1;

    private OpenedGravePlacement() {
    }

    public static boolean canPlace(WorldGenLevel level, BlockPos grave, Direction facing, TagKey<Block> groundTag) {
        for (int distance = 1; distance <= PIT_LENGTH; distance++) {
            var column = grave.relative(facing, distance);
            var support = column.below(BONES_DEPTH + 1);
            if (!level.isInsideBuildHeight(support.getY()) || !level.ensureCanWrite(support)
                    || !level.getBlockState(support)
                            .isFaceSturdy(level, support, Direction.UP)
                    || !level.getFluidState(support)
                            .isEmpty()) {
                return false;
            }
            for (int height = -BONES_DEPTH; height <= CLEARANCE_HEIGHT; height++) {
                var pos = column.above(height);
                if (!level.isInsideBuildHeight(pos.getY()) || !level.ensureCanWrite(pos)) {
                    return false;
                }
                var state = level.getBlockState(pos);
                boolean suitable = height < 0 ?
                        state.is(groundTag) :
                        state.canBeReplaced();
                if (!suitable || state.hasBlockEntity() || !state.getFluidState().isEmpty()) {
                    return false;
                }
            }
        }
        return true;
    }

    public static boolean place(WorldGenLevel level, BlockPos grave, Direction facing) {
        Map<BlockPos, BlockState> previous = new LinkedHashMap<>();
        for (int distance = 1; distance <= PIT_LENGTH; distance++) {
            var column = grave.relative(facing, distance);
            var bones = distance == 1 ?
                    GSEBlocks.PILE_OF_BONES_SKULL :
                    GSEBlocks.PILE_OF_BONES;
            for (int height = -BONES_DEPTH; height <= CLEARANCE_HEIGHT; height++) {
                var pos = column.above(height);
                var state = (height == -BONES_DEPTH) ?
                        bones.get()
                                .defaultBlockState()
                                .setValue(PileOfBones.FACING, facing.getOpposite()) :
                        Blocks.AIR.defaultBlockState();
                var oldState = level.getBlockState(pos);
                if (!oldState.equals(state)) {
                    previous.put(pos, oldState);
                    if (!level.setBlock(pos, state, Block.UPDATE_CLIENTS)) {
                        for (var entry : previous.entrySet()) {
                            level.setBlock(entry.getKey(), entry.getValue(), Block.UPDATE_CLIENTS);
                        }
                        return false;
                    }
                }
            }
        }
        return true;
    }
}
