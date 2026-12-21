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
    OBELISK(NORTH, SOUTH, WEST, EAST, NW, NE, SW, SE, SHAFT, MIDDLE, MemorialPart.OBELISK, TIP),
    CELTIC_CROSS(MemorialPart.CELTIC_CROSS, CELTIC_TOP),
    STEVE(MemorialPart.STEVE, HEAD),
    VILLAGER(MemorialPart.VILLAGER, VILLAGER_HEAD),
    ANGEL(MemorialPart.ANGEL, ANGEL_HEAD),
    CREEPER(MemorialPart.CREEPER, CREEPER_HEAD),
    DOG(MemorialPart.DOG),
    CAT(MemorialPart.CAT);

    public final List<MemorialPart> parts;
    public final String path;

    EnumMemorialType(MemorialPart... parts) {
        this.parts = List.of(parts);
        this.path = "memorial_" + name().toLowerCase(Locale.ROOT);
    }
}
