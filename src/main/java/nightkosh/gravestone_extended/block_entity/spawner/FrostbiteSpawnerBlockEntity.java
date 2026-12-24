package nightkosh.gravestone_extended.block_entity.spawner;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.block.state.BlockState;
import nightkosh.gravestone_extended.core.GSEBlockEntities;

import static nightkosh.gravestone_extended.core.compatibility.WitheredLandsCompatibility.*;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public class FrostbiteSpawnerBlockEntity extends ASpawnerBlockEntity {

    private static final WeightedList<EntityType<?>> MOBS = WeightedList.<EntityType<?>>builder()
            .add(EntityTypes.FROSTBITE, 24)
            .add(BuiltInRegistries.ENTITY_TYPE.get(ZOMBIE_DOG).get().value(), 4)
            .add(BuiltInRegistries.ENTITY_TYPE.get(ZOMBIE_CAT).get().value(), 4)
            .add(BuiltInRegistries.ENTITY_TYPE.get(ZOMBIE_HORSE).get().value(), 3)
            .add(BuiltInRegistries.ENTITY_TYPE.get(FROSTBITE_CRAWLER).get().value(), 1)
            .build();

    public FrostbiteSpawnerBlockEntity(BlockPos pos, BlockState blockState) {
        super(GSEBlockEntities.SPAWNER_FROSTBITE.get(), pos, blockState);
    }

    @Override
    protected WeightedList<EntityType<?>> getMobs() {
        return MOBS;
    }

}
