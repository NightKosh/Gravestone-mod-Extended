package nightkosh.gravestone_extended.core;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import nightkosh.gravestone_extended.worldgen.SingleGraveFeature;
import nightkosh.gravestone_extended.worldgen.GraveStructureProcessor;
import nightkosh.gravestone_extended.worldgen.CemeteryProcessor;
import nightkosh.gravestone_extended.worldgen.MemorialStructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public final class GSEFeatures {
    private static final DeferredRegister<MapCodec<? extends StructureProcessor>> PROCESSORS =
            DeferredRegister.create(Registries.STRUCTURE_PROCESSOR, ModInfo.ID);

    private static final DeferredRegister<MapCodec<? extends Feature>> FEATURE_TYPES =
            DeferredRegister.create(Registries.FEATURE_TYPE, ModInfo.ID);

    static {
        PROCESSORS.register("grave", () -> GraveStructureProcessor.CODEC);
        PROCESSORS.register("memorial", () -> MemorialStructureProcessor.CODEC);
        PROCESSORS.register("abandoned_cemetery", () -> CemeteryProcessor.CODEC);
        FEATURE_TYPES.register("single_grave", () -> SingleGraveFeature.CODEC);
    }

    public static void register(IEventBus bus) {
        FEATURE_TYPES.register(bus);
        PROCESSORS.register(bus);
    }

}
