package nightkosh.gravestone_extended.core;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import nightkosh.gravestone_extended.dimension.catacombs.ChunkGeneratorCatacombs;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public final class GSEDimensions {

    public static final int CATACOMBS_EXIT_Y = 220;
    private static final String CATACOMBS_PATH = "catacombs";
    private static final DeferredRegister<MapCodec<? extends ChunkGenerator>> GENERATORS =
            DeferredRegister.create(Registries.CHUNK_GENERATOR, GSEModInfo.ID);

    public static final ResourceKey<Level> CATACOMBS = ResourceKey.create(
            Registries.DIMENSION, Identifier.fromNamespaceAndPath(GSEModInfo.ID, CATACOMBS_PATH));

    private GSEDimensions() {
    }

    public static void register(IEventBus bus) {
        GENERATORS.register(CATACOMBS_PATH, () -> ChunkGeneratorCatacombs.CODEC);
        GENERATORS.register(bus);
    }

}
