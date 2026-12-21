package nightkosh.gravestone_extended.block.memorial;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import nightkosh.gravestone.api.grave.EnumGraveMaterial;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public class MemorialPartBlock extends AMemorialBlock {

    public static final EnumProperty<MemorialPart> PART = EnumProperty.create("part", MemorialPart.class);
    public static final EnumProperty<EnumGraveMaterial> MATERIAL = EnumProperty.create("material", EnumGraveMaterial.class);

    public MemorialPartBlock(ResourceKey<Block> id) {
        super(id);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(PART, MATERIAL);
    }

    @Override
    protected BlockPos base(BlockState state, BlockPos pos) {
        var part = state.getValue(PART);
        return pos.subtract(part.offset(state.getValue(FACING)));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(PART)
                .shape(state.getValue(FACING));
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide() && player.isCreative()) {
            removeBase(state, level, pos, false);
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean moved) {
        super.affectNeighborsAfterRemoval(state, level, pos, moved);
        removeBase(state, level, pos, true);
    }

    private void removeBase(BlockState state, Level level, BlockPos pos, boolean drop) {
        var origin = base(state, pos);
        var root = level.getBlockState(origin);
        if (root.getBlock() instanceof Memorial block &&
                block.material == state.getValue(MATERIAL) &&
                root.getValue(FACING) == state.getValue(FACING) &&
                block.type.parts.contains(state.getValue(PART))) {
            level.destroyBlock(origin, drop);
        }
    }
}
