package nightkosh.gravestone_extended.block_entity;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import nightkosh.gravestone_extended.core.GSEBlockEntities;
import nightkosh.gravestone_extended.item.Corpse;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public final class ExecutionBlockEntity extends BlockEntity {
    private static final String CORPSE = "Corpse";
    private ItemStack corpse = ItemStack.EMPTY;

    public ExecutionBlockEntity(BlockPos pos, BlockState state) {
        super(GSEBlockEntities.EXECUTION.get(), pos, state);
    }

    public ItemStack getCorpse() {
        return corpse.copy();
    }

    private static boolean isCorpse(ItemStack stack) {
        return stack.getItem() instanceof Corpse && stack.getCount() == 1;
    }

    public boolean setCorpse(ItemStack stack) {
        if (stack.isEmpty() || isCorpse(stack)) {
            corpse = stack.copy();
            setChanged();
            return true;
        }
        return false;
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        corpse = input.read(CORPSE, ItemStack.CODEC)
                .filter(ExecutionBlockEntity::isCorpse)
                .orElse(ItemStack.EMPTY);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (!corpse.isEmpty()) {
            output.store(CORPSE, ItemStack.CODEC, corpse);
        }
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (level instanceof ServerLevel server && !corpse.isEmpty()) {
            Block.popResource(server, pos, corpse);
            corpse = ItemStack.EMPTY;
        }
    }

}
