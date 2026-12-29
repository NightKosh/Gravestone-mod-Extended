package nightkosh.gravestone_extended.block_entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.state.BlockState;
import nightkosh.gravestone.block_entity.AInscriptionBlockEntity;
import nightkosh.gravestone_extended.core.GSEBlockEntities;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public class MemorialBlockEntity extends AInscriptionBlockEntity {

    public static final int MAX_LENGTH = 512;

    public MemorialBlockEntity(BlockPos pos, BlockState state) {
        super(GSEBlockEntities.MEMORIAL.get(), pos, state);
    }

    @Override
    public boolean acceptsInscription(String text) {
        return !text.isBlank() && text.length() <= MAX_LENGTH;
    }

    @Override
    public double inscriptionReachExtension() {
        // The player can start editing from the highest part of the monument.
        return 4;
    }

    public void restore(ItemStack stack) {
        var tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)
                .copyTag();
        age = tag.getIntOr(TAG_AGE, 0);
        deathMessageJson = tag.getString(TAG_DEATH_MESSAGE)
                .orElse(null);
        setChanged();
    }

    public ItemStack asItem() {
        var state = getBlockState();
        var stack = new ItemStack(state.getBlock());
        var tag = new CompoundTag();
        if (deathMessageJson != null && !deathMessageJson.isBlank()) {
            tag.putString(TAG_DEATH_MESSAGE, deathMessageJson);
        }
        if (age > 0) {
            tag.putInt(TAG_AGE, age);
        }
        if (!tag.isEmpty()) {
            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        }
        return stack;
    }

}
