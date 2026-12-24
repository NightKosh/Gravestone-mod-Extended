package nightkosh.gravestone_extended.block.execution;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.CollisionContext;
import nightkosh.gravestone_extended.block_entity.ExecutionBlockEntity;
import nightkosh.gravestone_extended.core.GSEBlocks;
import org.jspecify.annotations.Nullable;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public final class BlockExecution extends Block implements EntityBlock {
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    public final EnumExecution type;

    public BlockExecution(ResourceKey<Block> id, EnumExecution type) {
        super(properties(id));
        this.type = type;
    }

    static Properties properties(ResourceKey<Block> id) {
        return Properties.of()
                .setId(id)
                .sound(BlockSoundSets.WOOD)
                .strength(1, 5)
                .noOcclusion()
                .pushReaction(PushReaction.IMMOVEABLE);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
    }

    @Override
    public ExecutionBlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ExecutionBlockEntity(pos, state);
    }

    private BlockState partState(ExecutionPartBlock.Part part, Direction facing) {
        return GSEBlocks.EXECUTION_PART.get()
                .defaultBlockState()
                .setValue(FACING, facing)
                .setValue(ExecutionPartBlock.TYPE, type)
                .setValue(ExecutionPartBlock.PART, part);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        var level = context.getLevel();
        var facing = context.getHorizontalDirection()
                .getOpposite();
        var border = level.getWorldBorder();
        if (context.getClickedFace() == Direction.DOWN) {
            return null;
        }
        for (var part : type.parts) {
            var pos = part.position(context.getClickedPos(), facing);
            if (!level.isInWorldBounds(pos) || !border.isWithinBounds(pos) ||
                    !level.isEmptyBlock(pos) || !level.isUnobstructed(partState(part, facing), pos, CollisionContext.empty())) {
                return null;
            }
        }
        return defaultBlockState()
                .setValue(FACING, facing);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        if (level instanceof ServerLevel server) {
            var facing = state.getValue(FACING);
            for (var part : type.parts) {
                server.setBlockAndUpdate(part.position(pos, facing), partState(part, facing));
            }
        }
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean moved) {
        super.affectNeighborsAfterRemoval(state, level, pos, moved);
        var facing = state.getValue(FACING);
        for (var part : type.parts) {
            var target = part.position(pos, facing);
            if (level.getBlockState(target) == partState(part, facing)) {
                level.removeBlock(target, false);
            }
        }
    }
}
