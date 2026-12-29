package nightkosh.gravestone_extended.core.event;

import com.mojang.datafixers.util.Pair;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.structure.pools.SinglePoolElement;

import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import nightkosh.gravestone_extended.core.GSEConfigs;
import nightkosh.gravestone_extended.core.GSEModInfo;
import nightkosh.gravestone_extended.worldgen.CemeteryProcessor;
import nightkosh.gravestone_extended.worldgen.GraveStructureProcessor;
import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import java.util.List;
import nightkosh.gravestone_extended.worldgen.EVillageType;

import java.util.ArrayList;

import static net.minecraft.resources.Identifier.withDefaultNamespace;
import static nightkosh.gravestone_extended.ModGravestoneExtended.LOGGER;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
@EventBusSubscriber(modid = GSEModInfo.ID)
public class GSEStructuresEvent {

    private static final ResourceKey<StructureProcessorList> EMPTY_PROCESSOR_LIST_KEY =
            ResourceKey.create(Registries.PROCESSOR_LIST, withDefaultNamespace("empty"));

    private static final int CEMETERY_WEIGHT = 1;
    private static final int MEMORIAL_WEIGHT = 1;
    private static final int UNDERTAKER_WEIGHT = 1;

    @SubscribeEvent
    public static void addNewVillageBuilding(final ServerAboutToStartEvent event) {
        var registries = event.getServer().registryAccess();
        var pools = registries.lookupOrThrow(Registries.TEMPLATE_POOL);
        if (GSEConfigs.GENERATE_VILLAGE_MEMORIALS.get()) {
            for (var village : EVillageType.values()) {
                var pool = pools.getValue(village.memorialPool());
                if (pool != null && !pool.getTemplates().isEmpty()) {
                    var memorial = pool.getTemplates()
                            .getFirst()
                            .getFirst();
                    addBuildingToPool(pools, village.houses(), memorial, MEMORIAL_WEIGHT);
                    addBuildingToPool(pools, village.zombieHouses(), memorial, MEMORIAL_WEIGHT);
                }
            }
        }
        if (GSEConfigs.GENERATE_VILLAGE_CEMETERIES.get()) {
            if (GSEConfigs.DEBUG_MODE.get()) {
                LOGGER.info("ServerAboutToStartEvent event triggered. Going to add cemetery");
            }
            var graves = GraveStructureProcessor.INSTANCE;
            var normal = Holder.direct(new StructureProcessorList(List.of(graves)));
            for (var village : EVillageType.values()) {
                var abandoned = Holder.direct(new StructureProcessorList(List.of(
                        new CemeteryProcessor(village == EVillageType.DESERT), graves)));
                var template = village.cemetery().toString();
                var cemetery = SinglePoolElement.single(template, normal)
                        .apply(StructureTemplatePool.Projection.RIGID);
                var zombieCemetery = SinglePoolElement.single(template, abandoned)
                        .apply(StructureTemplatePool.Projection.RIGID);
                addBuildingToPool(pools, village.houses(), cemetery, CEMETERY_WEIGHT);
                addBuildingToPool(pools, village.zombieHouses(), zombieCemetery, CEMETERY_WEIGHT);
            }
        }
        if (GSEConfigs.GENERATE_UNDERTAKER_HOUSE.get()) {
            if (GSEConfigs.DEBUG_MODE.get()) {
                LOGGER.info("ServerAboutToStartEvent event triggered. Going to add undertaker house");
            }
            var processors = registries.lookupOrThrow(Registries.PROCESSOR_LIST);
            for (var village : EVillageType.values()) {
                var template = village.undertaker().toString();
                addUndertaker(pools, processors, village.houses(), template, EMPTY_PROCESSOR_LIST_KEY);
                addUndertaker(pools, processors, village.zombieHouses(), template, village.zombieProcessors());
            }
        }
    }

    private static void addUndertaker(Registry<StructureTemplatePool> pools,
            Registry<StructureProcessorList> processors, Identifier houses, String template,
            ResourceKey<StructureProcessorList> key) {
        processors.get(key).ifPresent(list -> {
            var house = SinglePoolElement.legacy(template, list)
                    .apply(StructureTemplatePool.Projection.RIGID);
            addBuildingToPool(pools, houses, house, UNDERTAKER_WEIGHT);
        });
    }

    private static void addBuildingToPool(
            Registry<StructureTemplatePool> pools, Identifier id, StructurePoolElement piece, int weight) {
        pools.get(id).ifPresent(holder -> {
            var pool = holder.value();
            var entries = new ArrayList<>(pool.rawTemplates);
            entries.add(Pair.of(piece, weight));
            pool.rawTemplates = entries;
            // Jigsaw shuffles the expanded list, just like StructureTemplatePool's constructor.
            for (int i = 0; i < weight; i++) {
                pool.templates.add(piece);
            }
        });
    }

}
