package nightkosh.gravestone_extended.worldgen;

import com.mojang.serialization.Codec;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public enum GraveVariant implements StringRepresentable {
    NORMAL("normal"),
    OPENED("opened"),
    RANDOM("random");

    public static final Codec<GraveVariant> CODEC = StringRepresentable.fromEnum(GraveVariant::values);
    // Preserve the old one-in-four chance of selecting an opened grave.
    private static final int OPENED_CHANCE_DENOMINATOR = 4;
    private final String serializedName;

    GraveVariant(String serializedName) {
        this.serializedName = serializedName;
    }

    @Override
    public String getSerializedName() {
        return serializedName;
    }

    public GraveVariant resolve(RandomSource random) {
        if (this == RANDOM) {
            return random.nextInt(OPENED_CHANCE_DENOMINATOR) == 0 ?
                    OPENED :
                    NORMAL;
        } else {
            return this;
        }
    }
}
