package nightkosh.gravestone_extended.dimension.catacombs;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public final class ChunkGeneratorCatacombs extends FlatLevelSource {
    public static final MapCodec<ChunkGeneratorCatacombs> CODEC = FlatLevelGeneratorSettings.CODEC
            .fieldOf("settings")
            .xmap(ChunkGeneratorCatacombs::new, ChunkGeneratorCatacombs::settings);

    // FlatLevelSource otherwise reports the Overworld's generation depth and a sea level of -63.
    private static final int HEIGHT = 256;
    private static final int SEA_LEVEL = 150;

    private ChunkGeneratorCatacombs(FlatLevelGeneratorSettings settings) {
        super(settings);
    }

    @Override
    protected MapCodec<ChunkGeneratorCatacombs> codec() {
        return CODEC;
    }

    @Override
    public int getGenDepth() {
        return HEIGHT;
    }

    @Override
    public int getSeaLevel() {
        return SEA_LEVEL;
    }

}
