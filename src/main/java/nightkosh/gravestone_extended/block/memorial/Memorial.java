package nightkosh.gravestone_extended.block.memorial;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import nightkosh.gravestone.api.grave.EnumGraveMaterial;
import nightkosh.gravestone_extended.block.enums.EnumMemorialType;
import nightkosh.gravestone_extended.block_entity.MemorialBlockEntity;
import nightkosh.gravestone_extended.core.GSEBlocks;

import java.util.List;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public class Memorial extends AMemorialBlock implements EntityBlock {

    public final EnumMemorialType type;
    public final EnumGraveMaterial material;
    private final VoxelShape shape;

    public Memorial(ResourceKey<Block> id, EnumMemorialType type, EnumGraveMaterial material) {
        super(id);
        this.type = type;
        this.material = material;
        shape = switch (type) {
            case CROSS, OBELISK -> Shapes.or(box(0, 0, 0, 16, 12, 16), box(3, 12, 3, 13, 16, 13));
            case DOG, CAT -> Shapes.or(box(0, 0, 0, 16, 8, 16), box(3, 8, 3, 13, 16, 13));
            case CELTIC_CROSS -> Shapes.or(box(0, 0, 0, 16, 6, 16), box(5, 6, 5, 11, 16, 11));
            default -> Shapes.or(box(0, 0, 0, 16, 2, 16), box(2, 2, 2, 14, 14, 14),
                    box(0, 14, 0, 16, 16, 16));
        };
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shape;
    }

    @Override
    public MemorialBlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MemorialBlockEntity(pos, state);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        var facing = context.getHorizontalDirection()
                .getOpposite();
        var level = context.getLevel();
        var border = level.getWorldBorder();
        for (var part : type.parts) {
            var pos = context.getClickedPos()
                    .offset(part.offset(facing));
            var state = level.getBlockState(pos);
            var fluid = state.getFluidState();
            if (!level.isInWorldBounds(pos) || !border.isWithinBounds(pos) ||
                    !state.canBeReplaced() || !fluid.isEmpty() ||
                    !level.isUnobstructed(partState(part, facing), pos, CollisionContext.empty())) {
                return null;
            }
        }
        return defaultBlockState()
                .setValue(FACING, facing);
    }

    private BlockState partState(MemorialPart part, Direction facing) {
        return GSEBlocks.MEMORIAL_PART.get()
                .defaultBlockState()
                .setValue(FACING, facing)
                .setValue(MemorialPartBlock.PART, part)
                .setValue(MemorialPartBlock.MATERIAL, material);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof MemorialBlockEntity memorial) {
            memorial.restore(stack);
            var facing = state.getValue(FACING);
            for (var part : type.parts) {
                level.setBlockAndUpdate(pos.offset(part.offset(facing)), partState(part, facing));
            }
            level.sendBlockUpdated(pos, state, state, UPDATE_CLIENTS);
        }
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean moved) {
        super.affectNeighborsAfterRemoval(state, level, pos, moved);
        var facing = state.getValue(FACING);
        for (var part : type.parts) {
            var target = pos.offset(part.offset(facing));
            if (level.getBlockState(target) == partState(part, facing)) {
                level.removeBlock(target, false);
            }
        }
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        if (params.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof MemorialBlockEntity memorial) {
            return List.of(memorial.asItem());
        }
        return List.of(new ItemStack(this));
    }
}
