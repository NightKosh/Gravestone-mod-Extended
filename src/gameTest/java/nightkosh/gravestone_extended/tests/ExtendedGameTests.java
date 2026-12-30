package nightkosh.gravestone_extended.tests;

import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredRegister;
import java.util.function.Consumer;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
@Mod(ExtendedGameTests.ID)
public class ExtendedGameTests {
    public static final String ID = "gravestone_extended_tests";

    public ExtendedGameTests(IEventBus bus) {
        DeferredRegister<Consumer<GameTestHelper>> functions =
                DeferredRegister.create(Registries.TEST_FUNCTION, ID);
        functions.register("composition", () -> GraveLootIntegrationTest::checkComposition);
        functions.register("spawn_eggs", () -> GraveLootVariantsTest::checkEggs);
        functions.register("collectibles", () -> GraveLootVariantsTest::checkCollectibles);
        functions.register("equipment_loot", () -> GraveLootVariantsTest::checkEquipment);
        functions.register("names", () -> GraveNamesIntegrationTest::check);
        functions.register("opened_grave", () -> OpenedGraveIntegrationTest::check);
        functions.register("cemetery", () -> VillageCemeteryTest::check);
        functions.register("memorial", () -> MemorialIntegrationTest::check);
        functions.register("unloaded_cemetery", () -> UnloadedCemeteryTest::check);

        functions.register("mausoleum", () -> MausoleumTest::check);
        functions.register("catacombs_layout", () -> CatacombsLayoutTest::check);
        functions.register("catacombs_dimension", () -> CatacombsDimensionTest::check);
        functions.register("catacombs_portal", () -> CatacombsPortalTest::check);

        functions.register("bone_armor", () -> BoneArmorTest::check);
        functions.register("bone_tools", () -> BoneToolsTest::check);
        functions.register("costumes", () -> CostumeTest::check);
        functions.register("execution", () -> ExecutionTest::check);

        functions.register("brewing", () -> BrewingIntegrationTest::check);
        functions.register("night_stone", () -> NightStoneTest::check);
        functions.register("thunder_stone", () -> ThunderStoneTest::check);

        functions.register(bus);
    }
}
