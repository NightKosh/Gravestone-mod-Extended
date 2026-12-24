package nightkosh.gravestone_extended.structures.catacombs.dimension;

import net.minecraft.util.StringRepresentable;

import java.util.Locale;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public enum RoomType implements StringRepresentable {
    // Inclusive legacy block coordinates converted to spans. The last column is depth below the floor.
    PORTAL(23, 14, 23, 7),
    CORRIDOR(5, 5, 5, 0),
    GRAVE_CORRIDOR(7, 5, 5, 0),
    TRAP_CORRIDOR(7, 5, 5, 0),
    SPIDERS_CORRIDOR(5, 5, 13, 0),
    CROSSING(13, 6, 13, 0),
    CREEPER_ROOM(11, 14, 11, 8),
    ENDER_HALL(13, 5, 19, 0),
    GRAVE_HALL(17, 7, 19, 0),
    STATUES_HALL(11, 6, 19, 0),
    BRIDGE(13, 14, 8, 8),
    TREASURY(7, 5, 8, 0),
    STAIRS(5, 17, 13, 12),
    WITHER_HALL(23, 11, 24, 0);

    public final int width;
    public final int height;
    public final int length;
    public final int belowFloor;

    RoomType(int width, int height, int length, int belowFloor) {
        this.width = width;
        this.height = height;
        this.length = length;
        this.belowFloor = belowFloor;
    }

    public boolean branches() {
        return this == PORTAL || this == CROSSING || this == CREEPER_ROOM;
    }

    @Override
    public String getSerializedName() {
        return name()
                .toLowerCase(Locale.ROOT);
    }
}
