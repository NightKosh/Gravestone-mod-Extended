package nightkosh.gravestone_extended.block.execution;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Locale;

import static nightkosh.gravestone_extended.block.execution.BlockExecution.FACING;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public final class ExecutionPartBlock extends Block {
    public static final EnumProperty<Part> PART = EnumProperty.create("part", Part.class);
    public static final EnumProperty<EnumExecution> TYPE = EnumProperty.create("type", EnumExecution.class);

    public enum Part implements StringRepresentable {
        MIDDLE(0, 1, 0), TOP(0, 2, 0),
        FRONT(0, 0, 1), FRONT_MIDDLE(0, 1, 1), FRONT_TOP(0, 2, 1),
        LEFT(-1, 0, 0), LEFT_TOP(-1, 1, 0), RIGHT(1, 0, 0), RIGHT_TOP(1, 1, 0);

        private final int right;
        private final int height;
        private final int forward;

        Part(int right, int height, int forward) {
            this.right = right;
            this.height = height;
            this.forward = forward;
        }

        public BlockPos position(BlockPos base, Direction facing) {
            return base.above(height)
                    .relative(facing, forward)
                    .relative(facing.getClockWise(), right);
        }

        private Part mirrored() {
            return switch (this) {
                case LEFT -> RIGHT;
                case RIGHT -> LEFT;
                case LEFT_TOP -> RIGHT_TOP;
                case RIGHT_TOP -> LEFT_TOP;
                default -> this;
            };
        }

        @Override
        public String getSerializedName() {
            return name()
                    .toLowerCase(Locale.ROOT);
        }
    }

    public ExecutionPartBlock(ResourceKey<Block> id) {
        super(BlockExecution.properties(id)
                .noLootTable());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, PART, TYPE);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        if (mirror == Mirror.NONE) {
            return state;
        }
        var part = state.getValue(PART);
        return state.setValue(FACING, mirror.mirror(state.getValue(FACING)))
                .setValue(PART, part.mirrored());
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        var part = state.getValue(PART);
        if (part.right == 0) {
            return Shapes.block();
        }
        // Only the inner half of each side cell belongs to the stocks.
        var facing = state.getValue(FACING);
        var inward = part.right > 0
                ? facing.getCounterClockWise()
                : facing.getClockWise();
        return switch (inward) {
            case NORTH -> box(0, 0, 0, 16, 16, 8);
            case SOUTH -> box(0, 0, 8, 16, 16, 16);
            case EAST -> box(8, 0, 0, 16, 16, 16);
            case WEST -> box(0, 0, 0, 8, 16, 16);
            default -> Shapes.block();
        };
    }

    private BlockPos base(BlockState state, BlockPos pos) {
        var part = state.getValue(PART);
        return pos.subtract(part.position(BlockPos.ZERO, state.getValue(FACING)));
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        var root = level.getBlockState(base(state, pos));
        if (root.getBlock() instanceof BlockExecution block && block.type == state.getValue(TYPE)) {
            return new ItemStack(block);
        }
        return ItemStack.EMPTY;
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (level instanceof ServerLevel server && player.isCreative()) {
            removeBase(state, server, pos, false);
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean moved) {
        super.affectNeighborsAfterRemoval(state, level, pos, moved);
        removeBase(state, level, pos, true);
    }

    private void removeBase(BlockState state, ServerLevel level, BlockPos pos, boolean drop) {
        var origin = base(state, pos);
        var root = level.getBlockState(origin);
        if (root.getBlock() instanceof BlockExecution block && block.type == state.getValue(TYPE) &&
                root.getValue(FACING) == state.getValue(FACING) && block.type.parts.contains(state.getValue(PART))) {
            level.destroyBlock(origin, drop);
        }
    }
}
