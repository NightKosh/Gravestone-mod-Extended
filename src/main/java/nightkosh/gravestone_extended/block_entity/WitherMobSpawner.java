package nightkosh.gravestone_extended.block_entity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.InclusiveRange;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.SpawnData;
import net.minecraft.world.level.lighting.LightEngine;
import nightkosh.gravestone_extended.block_entity.spawner.ASpawnerBlockEntity;

import javax.annotation.Nonnull;
import java.util.Optional;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public class WitherMobSpawner extends MobSpawner {

    protected static final int PLAYER_RANGE = 8;

    public WitherMobSpawner(ASpawnerBlockEntity blockEntity, WeightedList<EntityType<?>> mobList) {
        super(blockEntity, mobList);
        this.requiredPlayerRange = PLAYER_RANGE;
        this.spawnCount = 1;
        // The boss altar is lit by permanent fires and glowstone.
        var light = new InclusiveRange<>(0, LightEngine.MAX_LEVEL);
        var rules = new SpawnData.CustomSpawnRules(light, light);
        setNextSpawnData(null, blockEntity.getBlockPos(),
                new SpawnData(new CompoundTag(), Optional.of(rules), Optional.empty()));
    }

    @Override
    protected void doAfterSpawn(@Nonnull ServerLevel level, @Nonnull BlockPos pos) {
        level.destroyBlock(pos, false);
    }

}
