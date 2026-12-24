package nightkosh.gravestone_extended.block.haunted_chest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import nightkosh.gravestone_extended.core.GSEBlocks;
import nightkosh.gravestone_extended.core.compatibility.WitheredLandsCompatibility;

import static net.minecraft.resources.Identifier.withDefaultNamespace;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public class HauntedChestBats extends ABlockHauntedChest {

    private static final Identifier[] BATS = {
            withDefaultNamespace("bat"),
            WitheredLandsCompatibility.BAT_CAVE,
            WitheredLandsCompatibility.BAT_VAMPIRE,
            WitheredLandsCompatibility.BAT_ICE,
            WitheredLandsCompatibility.BAT_BLAZING,
            WitheredLandsCompatibility.BAT_WITHERED
    };

    private static final int BATS_COUNT = 7;

    public HauntedChestBats() {
        super(GSEBlocks.CHEST_WITH_BATS_RK);
    }

    @Override
    public void spawnMobs(ServerLevel level, BlockPos pos) {
        for (int i = 0; i < BATS_COUNT; i++) {
            var type = BuiltInRegistries.ENTITY_TYPE.get(BATS[level.getRandom().nextInt(BATS.length)]);
            if (type.isPresent() && type.get().value() != null) {
                var crawler = type.get().value().create(level, EntitySpawnReason.EVENT);
                crawler.snapTo(pos.getX() + 0.5, pos.getY() + 0.7, pos.getZ() + 0.5, 0, 0);
                level.addFreshEntity(crawler);
            }

            EntityTypes.BAT.spawn(level, bat -> bat.setResting(false), pos.above(), EntitySpawnReason.TRIGGERED, false, false);
        }
    }

}
