package nightkosh.gravestone_extended.core;

import com.mojang.serialization.MapCodec;
import java.util.function.Supplier;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import nightkosh.gravestone_extended.structures.catacombs.surface.CatacombsStructure;
import nightkosh.gravestone_extended.structures.catacombs.surface.GraveYard;
import nightkosh.gravestone_extended.structures.catacombs.surface.GraveYardFeature;
import nightkosh.gravestone_extended.structures.catacombs.surface.Mausoleum;
import nightkosh.gravestone_extended.structures.catacombs.surface.MausoleumFeature;
import nightkosh.gravestone_extended.structures.catacombs.surface.MausoleumEntrance;
import nightkosh.gravestone_extended.structures.catacombs.surface.CatacombsEntrance;
import nightkosh.gravestone_extended.structures.catacombs.surface.MausoleumPortal;
import nightkosh.gravestone_extended.structures.catacombs.dimension.CatacombsPortal;
import nightkosh.gravestone_extended.structures.catacombs.dimension.CatacombsRoomFeature;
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
    private static final DeferredRegister<StructureType<?>> STRUCTURES =
            DeferredRegister.create(Registries.STRUCTURE_TYPE, GSEModInfo.ID);
    private static final DeferredRegister<StructurePieceType> PIECES =
            DeferredRegister.create(Registries.STRUCTURE_PIECE, GSEModInfo.ID);

    public static final Supplier<StructureType<CatacombsStructure>> CATACOMBS =
            STRUCTURES.register("catacombs", () -> () -> CatacombsStructure.CODEC);
    public static final Supplier<StructurePieceType> CATACOMBS_GRAVEYARD =
            PIECES.register("catacombs_graveyard", () -> (context, tag) -> new GraveYard(tag));
    public static final Supplier<StructurePieceType> MAUSOLEUM =
            PIECES.register("mausoleum", () -> (context, tag) -> new Mausoleum(tag));
    public static final Supplier<StructurePieceType> MAUSOLEUM_ENTRANCE =
            PIECES.register("mausoleum_entrance", () -> (context, tag) -> new MausoleumEntrance(tag));
    public static final Supplier<StructurePieceType> CATACOMBS_ENTRANCE =
            PIECES.register("catacombs_entrance", () -> (context, tag) -> new CatacombsEntrance(tag));
    public static final Supplier<StructurePieceType> MAUSOLEUM_PORTAL =
            PIECES.register("mausoleum_portal", () -> (context, tag) -> new MausoleumPortal(tag));
    public static final Supplier<StructurePieceType> CATACOMBS_PORTAL =
            PIECES.register("catacombs_portal", () -> (context, tag) -> new CatacombsPortal(tag));

    private static final DeferredRegister<MapCodec<? extends StructureProcessor>> PROCESSORS =
            DeferredRegister.create(Registries.STRUCTURE_PROCESSOR, GSEModInfo.ID);

    private static final DeferredRegister<MapCodec<? extends Feature>> FEATURE_TYPES =
            DeferredRegister.create(Registries.FEATURE_TYPE, GSEModInfo.ID);

    static {
        PROCESSORS.register("grave", () -> GraveStructureProcessor.CODEC);
        PROCESSORS.register("memorial", () -> MemorialStructureProcessor.CODEC);
        PROCESSORS.register("abandoned_cemetery", () -> CemeteryProcessor.CODEC);
        FEATURE_TYPES.register("catacombs_graveyard", () -> GraveYardFeature.CODEC);
        FEATURE_TYPES.register("catacombs_mausoleum", () -> MausoleumFeature.CODEC);
        FEATURE_TYPES.register("catacombs_room", () -> CatacombsRoomFeature.CODEC);
        FEATURE_TYPES.register("single_grave", () -> SingleGraveFeature.CODEC);
    }

    public static void register(IEventBus bus) {
        STRUCTURES.register(bus);
        PIECES.register(bus);
        FEATURE_TYPES.register(bus);
        PROCESSORS.register(bus);
    }

}
