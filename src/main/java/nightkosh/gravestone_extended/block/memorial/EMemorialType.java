package nightkosh.gravestone_extended.block.memorial;

import java.util.List;
import java.util.Locale;

import static nightkosh.gravestone_extended.block.memorial.EMemorialPart.*;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public enum EMemorialType {
    CROSS(NORTH, SOUTH, WEST, EAST, NW, NE, SW, SE,
            SHAFT, MIDDLE, EMemorialPart.CROSS, TOP, LEFT, RIGHT),
    OBELISK(OBELISK_NORTH, OBELISK_SOUTH, OBELISK_WEST, OBELISK_EAST,
            OBELISK_NW, OBELISK_NE, OBELISK_SW, OBELISK_SE,
            OBELISK_SHAFT, OBELISK_MIDDLE, EMemorialPart.OBELISK, TIP),
    CELTIC_CROSS(EMemorialPart.CELTIC_CROSS, CELTIC_TOP, CELTIC_TIP,
            CELTIC_LOWER_LEFT, CELTIC_LOWER_RIGHT, CELTIC_LEFT,
            CELTIC_RIGHT, CELTIC_UPPER_LEFT, CELTIC_UPPER_RIGHT),
    STEVE(EMemorialPart.STEVE, HEAD),
    VILLAGER(EMemorialPart.VILLAGER, VILLAGER_HEAD),
    ANGEL(EMemorialPart.ANGEL, ANGEL_HEAD, ANGEL_LEFT, ANGEL_RIGHT,
            ANGEL_LEFT_TIP, ANGEL_RIGHT_TIP, ANGEL_BACK),
    CREEPER(EMemorialPart.CREEPER, CREEPER_HEAD),
    DOG(EMemorialPart.DOG, DOG_HEAD),
    CAT(EMemorialPart.CAT);

    public final List<EMemorialPart> parts;
    public final String path;

    EMemorialType(EMemorialPart... parts) {
        this.parts = List.of(parts);
        this.path = "memorial_" + name().toLowerCase(Locale.ROOT);
    }

}
