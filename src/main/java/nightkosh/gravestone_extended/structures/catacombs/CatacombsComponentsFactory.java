package nightkosh.gravestone_extended.structures.catacombs;

import net.minecraft.util.RandomSource;
import nightkosh.gravestone_extended.structures.catacombs.ACatacombsBaseComponent.ComponentSide;
import nightkosh.gravestone_extended.structures.catacombs.dimension.Room;
import nightkosh.gravestone_extended.structures.catacombs.dimension.ERoomType;

import static nightkosh.gravestone_extended.structures.catacombs.dimension.ERoomType.*;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public final class CatacombsComponentsFactory {
    private static final int TREASURY_MIN_COMPONENTS = 30;

    private CatacombsComponentsFactory() {
    }

    public static ERoomType choose(Room.Exit exit, RandomSource random, int level, int placed) {
        var type = select(exit, random, level);
        if (type == TREASURY && placed < TREASURY_MIN_COMPONENTS) {
            return corridor(random);
        }
        return type;
    }

    // Cumulative percentages from the original per-level tables.
    private static ERoomType select(Room.Exit exit, RandomSource random, int level) {
        if (exit.side() != ComponentSide.FRONT) {
            return (level > 1 && random.nextInt(100) < 5) ?
                    TREASURY :
                    CORRIDOR;
        }
        if (exit.from() != CORRIDOR) {
            return CORRIDOR;
        }
        int roll = random.nextInt(100);
        if (level == 1) {
            if (roll < 5) {
                return HALL_ENDER;
            } else if (roll < 10) {
                return CORRIDOR_SPIDERS;
            } else if (roll < 25) {
                return crossing(random);
            }
        } else if (roll < 5) {
            return TREASURY;
        } else if (roll < 10) {
            return BRIDGE;
        } else if (roll < 20) {
            return random.nextInt(10) < 2 ?
                    HALL_STATUES :
                    HALL_GRAVE;
        } else if (roll < 30) {
            return HALL_ENDER;
        } else if (roll < 40) {
            return CORRIDOR_SPIDERS;
        } else if (roll < 55) {
            return crossing(random);
        }
        return corridor(random);
    }

    private static ERoomType corridor(RandomSource random) {
        int roll = random.nextInt(100);
        if (roll < 10) {
            return CORRIDOR_TRAP;
        } else if (roll < 65) {
            return CORRIDOR_GRAVE;
        }
        return CORRIDOR;
    }

    private static ERoomType crossing(RandomSource random) {
        return random.nextInt(100) < 10 ?
                CREEPER_ROOM :
                CROSSING;
    }

}
