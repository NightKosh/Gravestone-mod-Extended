package nightkosh.gravestone_extended.block.memorial;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import nightkosh.gravestone_extended.item.CemeteryKey;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import nightkosh.gravestone.core.GSItems;
import nightkosh.gravestone.helper.GraveStoneHelper;
import nightkosh.gravestone_extended.block_entity.MemorialBlockEntity;
import nightkosh.gravestone_extended.gui.MemorialChiselScreen;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public abstract class AMemorialBlock extends Block {

    protected static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;

    protected AMemorialBlock(ResourceKey<Block> id) {
        super(Properties.of()
                .setId(id)
                .strength(1)
                .noOcclusion()
                .noLootTable()
                .pushReaction(PushReaction.IMMOVEABLE));
    }

    protected BlockPos base(BlockState state, BlockPos pos) {
        return pos;
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        if (level.getBlockEntity(base(state, pos)) instanceof MemorialBlockEntity memorial) {
            if (includeData) {
                return memorial.asItem();
            }
            return new ItemStack(memorial.getBlockState().getBlock());
        }
        return ItemStack.EMPTY;
    }

    @Override
    protected InteractionResult useItemOn(
            ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.getItem() instanceof CemeteryKey key) {
            if (level instanceof ServerLevel serverLevel) {
                return key.bind(stack, serverLevel, base(state, pos), player);
            }
            return InteractionResult.SUCCESS;
        }
        if (stack.is(GSItems.CHISEL.get()) &&
                level.getBlockEntity(base(state, pos)) instanceof MemorialBlockEntity memorial &&
                (memorial.getDeathMessageJson() == null || memorial.getDeathMessageJson().isBlank())) {
            if (level.isClientSide()) {
                MemorialChiselScreen.open(memorial);
            } else if (!player.isCreative()) {
                stack.setDamageValue(stack.getDamageValue() + 1);
            }
            return InteractionResult.SUCCESS;
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override
    protected InteractionResult useWithoutItem(
            BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide() && level.getBlockEntity(base(state, pos)) instanceof MemorialBlockEntity memorial) {
            var json = memorial.getDeathMessageJson();
            if (json != null && !json.isBlank()) {
                player.sendSystemMessage(GraveStoneHelper.readInscription(json, level.registryAccess()));
            }
            if (memorial.getAge() > 0) {
                player.sendSystemMessage(Component.translatable("item.grave.age")
                        .append(" " + memorial.getAge() + " ")
                        .append(Component.translatable("item.grave.days")));
            }
        }
        return InteractionResult.SUCCESS;
    }
}
