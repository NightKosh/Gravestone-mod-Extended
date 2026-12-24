package nightkosh.gravestone_extended.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public final class CatacombsPlacement {
    private CatacombsPlacement() {
    }

    public static boolean isOutsideCatacombs(WorldGenLevel level, BlockPos pos) {
        // TODO: Once catacombs generation is restored, check world structure data for
        // catacombs within the legacy 100-block range on both horizontal axes.
        // Do not keep a global coordinate list or generate neighboring chunks here.
        return true;
    }
}
