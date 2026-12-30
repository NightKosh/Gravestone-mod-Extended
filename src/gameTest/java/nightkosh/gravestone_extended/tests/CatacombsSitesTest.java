package nightkosh.gravestone_extended.tests;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.BuiltinStructureSets;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.Structure.GenerationContext;
import net.minecraft.world.level.LevelHeightAccessor;
import nightkosh.gravestone_extended.core.GSEModInfo;
import nightkosh.gravestone_extended.structures.catacombs.surface.CatacombsSites;

final class CatacombsSitesTest {
    public static void check(GameTestHelper helper) {
        var level = helper.getLevel();
        var registries = level.registryAccess();
        var sets = registries.lookupOrThrow(Registries.STRUCTURE_SET);
        var id = Identifier.fromNamespaceAndPath(GSEModInfo.ID, "catacombs");
        var set = sets.getOrThrow(ResourceKey.create(Registries.STRUCTURE_SET, id));
        var spread = (RandomSpreadStructurePlacement) set.value()
                .placement();
        var biomes = registries.getOrThrow(ResourceKey.create(Registries.STRUCTURE, id))
                .value()
                .biomes();
        for (var key : List.of(Biomes.PLAINS, Biomes.FOREST, Biomes.SNOWY_PLAINS, Biomes.TAIGA)) {
            helper.assertTrue(biomes.contains(registries.getOrThrow(key)), "Missing biome " + key);
        }
        for (var key : List.of(Biomes.SWAMP, Biomes.JUNGLE, Biomes.OCEAN, Biomes.FROZEN_OCEAN,
                Biomes.SNOWY_SLOPES, Biomes.WINDSWEPT_FOREST, Biomes.DESERT)) {
            helper.assertTrue(!biomes.contains(registries.getOrThrow(key)), "Unexpected biome " + key);
        }

        // Include both sets even when the flat test preset disables natural structures.
        long seed = 12345L;
        var generator = new FlatLevelSource(FlatLevelGeneratorSettings.getDefault(
                registries.lookupOrThrow(Registries.BIOME), sets, registries.lookupOrThrow(Registries.PLACED_FEATURE)));
        var random = RandomState.createForGenerator(registries.lookupOrThrow(Registries.NOISE), seed, generator, level);
        int thickness = generator.settings()
                .getLayers()
                .size();
        var heights = LevelHeightAccessor.create(74 - thickness, level.getHeight());
        var climate = random.createClimateSampler(SamplerContext.EMPTY_UNCACHED);
        var state = ChunkGeneratorStructureState.createForNormal(random, seed, ChunkPos.ZERO,
                generator.getBiomeSource(), sets);
        var villages = sets.getOrThrow(BuiltinStructureSets.VILLAGES);
        var accepted = new ArrayList<ChunkPos>();
        int attempts = 0;
        int nearVillages = 0;
        int radius = 256;
        for (int x = -radius; x < radius; x += spread.spacing()) {
            for (int z = -radius; z < radius; z += spread.spacing()) {
                var chunk = spread.getPotentialStructureChunk(seed, x, z);
                if (!spread.isStructureChunk(state, chunk.x(), chunk.z())) {
                    continue;
                }
                attempts++;
                var context = new GenerationContext(registries, generator, generator.getBiomeSource(),
                        climate, random, level.getStructureTemplateManager(), seed, chunk, heights, biomes::contains);
                var site = new CatacombsSites(context, state, BlockPos.ZERO);
                var floor = site.findFloor();
                if (state.hasStructureChunkInRange(villages, chunk.x(), chunk.z(), 12)) {
                    nearVillages++;
                    helper.assertTrue(floor.isEmpty(), "Village conflict " + chunk);
                }
                if (floor.isPresent()) {
                    for (var other : accepted) {
                        helper.assertTrue(chunk.getChessboardDistance(other) >= 94, "Catacombs too close");
                    }
                    helper.assertTrue(new CatacombsSites(context, state, chunk.getMiddleBlockPosition(0))
                            .findFloor()
                            .isEmpty(), "Spawn exclusion");
                    accepted.add(chunk);
                }
            }
        }
        helper.assertTrue(attempts > 40 && attempts < 95, "Expected about 65 attempts, got " + attempts);
        helper.assertTrue(nearVillages > 0 && accepted.size() > 1, "Villages " + nearVillages + ", accepted " + accepted.size());

        var atLimit = LevelHeightAccessor.create(75 - thickness, level.getHeight());
        var high = new GenerationContext(registries, generator, generator.getBiomeSource(),
                climate, random, level.getStructureTemplateManager(), seed, accepted.getFirst(), atLimit, biomes::contains);
        helper.assertTrue(new CatacombsSites(high, state, BlockPos.ZERO)
                .findFloor()
                .isEmpty(), "Average surface height of 75 must be rejected");
    }
}
