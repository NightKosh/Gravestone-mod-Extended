package nightkosh.gravestone_extended.block_entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestLidController;
import net.minecraft.world.level.block.entity.LidBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import nightkosh.gravestone_extended.block.haunted_chest.ABlockHauntedChest;
import nightkosh.gravestone_extended.core.GSEBlockEntities;
import nightkosh.gravestone_extended.core.GSEConfigs;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public class HauntedChestBlockEntity extends BlockEntity implements LidBlockEntity {

    private static final int OPEN_DURATION_TICKS = 50;
    private static final int SPAWN_DELAY_TICKS = 5;
    private static final float SOUND_VOLUME = 0.5F;
    private final ChestLidController lid = new ChestLidController();
    private int openTicks;

    public HauntedChestBlockEntity(BlockPos pos, BlockState state) {
        super(GSEBlockEntities.HAUNTED_CHEST.get(), pos, state);
    }

    public void openChest() {
        if (this.level instanceof ServerLevel && this.openTicks == 0) {
            this.openTicks = OPEN_DURATION_TICKS;
            this.sync();
            this.level.playSound(null, this.worldPosition, SoundEvents.CHEST_OPEN, SoundSource.BLOCKS, SOUND_VOLUME, 1);
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, HauntedChestBlockEntity chest) {
        if (chest.openTicks > 0) {
            chest.openTicks--;
            chest.setChanged();
            if (chest.openTicks == OPEN_DURATION_TICKS - SPAWN_DELAY_TICKS
                    && state.getBlock() instanceof ABlockHauntedChest hauntedChest) {
                hauntedChest.spawnMobs((ServerLevel) level, pos);
            }
            if (chest.openTicks == 0) {
                level.playSound(null, pos, SoundEvents.CHEST_CLOSE, SoundSource.BLOCKS, SOUND_VOLUME, 1);
                if (GSEConfigs.REPLACE_HAUNTED_CHEST.get()) {
                    level.setBlock(pos, Blocks.CHEST.defaultBlockState()
                            .setValue(ChestBlock.FACING, state.getValue(ABlockHauntedChest.FACING)), Block.UPDATE_ALL);
                } else {
                    chest.sync();
                }
            }
        }
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, HauntedChestBlockEntity chest) {
        chest.lid.shouldBeOpen(chest.openTicks > 0);
        chest.lid.tickLid();
    }

    @Override
    public float getOpenNess(float partialTicks) {
        return this.lid.getOpenness(partialTicks);
    }

    private void sync() {
        this.setChanged();
        if (this.level != null) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.openTicks = Math.clamp(input.getIntOr("OpenTicks", 0), 0, OPEN_DURATION_TICKS);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("OpenTicks", this.openTicks);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderGetter.Provider provider) {
        return this.saveCustomOnly(provider);
    }

}
