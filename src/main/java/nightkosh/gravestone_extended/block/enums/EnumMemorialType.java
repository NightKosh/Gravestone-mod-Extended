package nightkosh.gravestone_extended.block.enums;

import nightkosh.gravestone_extended.block.memorial.MemorialPart;

import java.util.List;
import java.util.Locale;

import static nightkosh.gravestone_extended.block.memorial.MemorialPart.*;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public enum EnumMemorialType {
    CROSS(NORTH, SOUTH, WEST, EAST, NW, NE, SW, SE, SHAFT, MIDDLE, MemorialPart.CROSS, TOP, LEFT, RIGHT),
    OBELISK(OBELISK_NORTH, OBELISK_SOUTH, OBELISK_WEST, OBELISK_EAST, OBELISK_NW, OBELISK_NE, OBELISK_SW, OBELISK_SE,
            OBELISK_SHAFT, OBELISK_MIDDLE, MemorialPart.OBELISK, TIP),
    CELTIC_CROSS(MemorialPart.CELTIC_CROSS, CELTIC_TOP, CELTIC_TIP, CELTIC_LOWER_LEFT, CELTIC_LOWER_RIGHT,
            CELTIC_LEFT, CELTIC_RIGHT, CELTIC_UPPER_LEFT, CELTIC_UPPER_RIGHT),
    STEVE(MemorialPart.STEVE, HEAD),
    VILLAGER(MemorialPart.VILLAGER, VILLAGER_HEAD),
    ANGEL(MemorialPart.ANGEL, ANGEL_HEAD, ANGEL_LEFT, ANGEL_RIGHT, ANGEL_LEFT_TIP, ANGEL_RIGHT_TIP, ANGEL_BACK),
    CREEPER(MemorialPart.CREEPER, CREEPER_HEAD),
    DOG(MemorialPart.DOG, DOG_HEAD),
    CAT(MemorialPart.CAT);

    public final List<MemorialPart> parts;
    public final String path;

    EnumMemorialType(MemorialPart... parts) {
        this.parts = List.of(parts);
        this.path = "memorial_" + name().toLowerCase(Locale.ROOT);
    }
}
