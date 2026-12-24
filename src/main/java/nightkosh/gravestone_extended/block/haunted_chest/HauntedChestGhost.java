package nightkosh.gravestone_extended.block.haunted_chest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import nightkosh.gravestone_extended.core.GSEBlocks;
import nightkosh.gravestone_extended.core.compatibility.WitheredLandsCompatibility;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public class HauntedChestGhost extends ABlockHauntedChest {

    private static final int GHOSTS_COUNT = 10;

    public HauntedChestGhost() {
        super(GSEBlocks.CHEST_WITH_GHOST_RK);
    }

    @Override
    public void spawnMobs(ServerLevel level, BlockPos pos) {
        for (int i = 0; i < GHOSTS_COUNT; i++) {
            var type = BuiltInRegistries.ENTITY_TYPE.get(WitheredLandsCompatibility.GHOST_LOST_SOUL);
            if (type.isPresent() && type.get().value() != null) {
                var ghost = type.get().value().create(level, EntitySpawnReason.EVENT);
                ghost.snapTo(pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5, 0, 0);
                level.addFreshEntity(ghost);
            }
        }
    }

}
