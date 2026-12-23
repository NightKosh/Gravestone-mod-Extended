package nightkosh.gravestone_extended.structures.catacombs.surface;

import java.util.OptionalInt;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.core.SectionPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BuiltinStructureSets;
import net.minecraft.world.level.levelgen.structure.Structure.GenerationContext;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import nightkosh.gravestone_extended.core.GSEConfigs;
import nightkosh.gravestone_extended.core.ModInfo;
import nightkosh.gravestone_extended.structures.catacombs.CatacombsGenerator;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public record CatacombsSites(GenerationContext context, ChunkGeneratorStructureState state, BlockPos spawn) {
    private static final Identifier ID = Identifier.fromNamespaceAndPath(ModInfo.ID, "catacombs");
    private static final int WIDTH = SectionPos.SECTION_SIZE;
    private static final int RANGE = (CatacombsGenerator.CATACOMBS_DISTANCE - 1) / WIDTH;
    private static final int VILLAGE_RANGE = CatacombsGenerator.VILLAGE_RANGE / WIDTH;

    static OptionalInt naturalFloor(GenerationContext context) {
        var server = ServerLifecycleHooks.getCurrentServer();
        if (server == null || !GSEConfigs.GENERATE_CATACOMBS.get()) {
            return OptionalInt.empty();
        }
        var level = server.overworld();
        var state = level.getChunkSource().getGeneratorState();
        // Only the Overworld owns the linked complex, even when other dimensions reuse its biomes.
        if (state.randomState() != context.randomState()) {
            return OptionalInt.empty();
        }
        var spawn = level.getRespawnData().pos();
        return new CatacombsSites(context, state, spawn).findFloor();
    }

    public OptionalInt findFloor() {
        var chunk = context.chunkPos();
        var floor = suitableFloor(chunk);
        if (floor.isEmpty()) {
            return floor;
        }
        // One draw per 8 x 8 chunks at frequency 0.016 gives 0.00025 attempts per chunk.
        // Compare eligible sites by seeded priority, independent of chunk loading order.
        var priorities = context.randomState().getOrCreateRandomFactory(ID);
        long priority = priorities.at(chunk.x(), 0, chunk.z()).nextLong();
        int lastX = chunk.x() + RANGE;
        int lastZ = chunk.z() + RANGE;
        for (var holder : state.possibleStructureSets()) {
            if (holder.is(ID) && holder.value().placement() instanceof RandomSpreadStructurePlacement spread) {
                int step = spread.spacing();
                for (int x = chunk.x() - RANGE; x < lastX + step; x += step) {
                    for (int z = chunk.z() - RANGE; z < lastZ + step; z += step) {
                        var other = spread.getPotentialStructureChunk(context.seed(), x, z);
                        if (other.equals(chunk) || chunk.getChessboardDistance(other) > RANGE ||
                                !spread.isStructureChunk(state, other.x(), other.z())) {
                            continue;
                        }
                        long rank = priorities.at(other.x(), 0, other.z()).nextLong();
                        boolean wins = rank < priority || (rank == priority && other.pack() < chunk.pack());
                        if (wins && suitableFloor(other).isPresent()) {
                            return OptionalInt.empty();
                        }
                    }
                }
            }
        }
        return floor;
    }

    private OptionalInt suitableFloor(ChunkPos chunk) {
        if (Math.abs(chunk.getMiddleBlockX() - spawn.getX()) < CatacombsGenerator.DISTANCE_FROM_SPAWN &&
                Math.abs(chunk.getMiddleBlockZ() - spawn.getZ()) < CatacombsGenerator.DISTANCE_FROM_SPAWN) {
            return OptionalInt.empty();
        }
        int size = CatacombsStructure.SIZE;
        int west = chunk.getMiddleBlockX() - size / 2;
        int north = chunk.getMiddleBlockZ() - size / 2;
        if (!context.couldValidBiomeExistInTerrainColumn(west, north)) {
            return OptionalInt.empty();
        }
        // Sample the old 16 x 16 height limit and the 14 x 14 foundation in one pass.
        var generator = context.chunkGenerator();
        int total = 0;
        int foundation = 0;
        for (int x = chunk.getMinBlockX(); x <= chunk.getMaxBlockX(); x++) {
            for (int z = chunk.getMinBlockZ(); z <= chunk.getMaxBlockZ(); z++) {
                int surface = generator.getFirstFreeHeight(
                        x, z, Heightmap.Types.WORLD_SURFACE_WG,
                        context.heightAccessor(), context.randomState());
                total += surface;
                if (x >= west && x < west + size && z >= north && z < north + size) {
                    foundation += Math.max(surface, generator.getSeaLevel() + 1);
                }
            }
        }
        if (total / (WIDTH * WIDTH) >= GSEConfigs.MAX_CATACOMBS_HEIGHT.get()) {
            return OptionalInt.empty();
        }
        int floor = foundation / (size * size) - 1;
        var biome = context.noiseBiomeResolver().getNoiseBiome(
                QuartPos.fromBlock(west),
                QuartPos.fromBlock(floor),
                QuartPos.fromBlock(north));
        if (context.validBiome().test(biome) && !nearVillage(chunk)) {
            return OptionalInt.of(floor);
        }
        return OptionalInt.empty();
    }

    private boolean nearVillage(ChunkPos chunk) {
        for (var holder : state.possibleStructureSets()) {
            if (holder.is(BuiltinStructureSets.VILLAGES)) {
                var villages = holder.value();
                // Predict starts without loading neighboring chunks or placing any village pieces.
                for (int x = chunk.x() - VILLAGE_RANGE; x <= chunk.x() + VILLAGE_RANGE; x++) {
                    for (int z = chunk.z() - VILLAGE_RANGE; z <= chunk.z() + VILLAGE_RANGE; z++) {
                        if (villages.placement().isStructureChunk(state, x, z) &&
                                villages.tryGenerateStartInChunk(
                                        context.chunkGenerator(), context.registryAccess(),
                                        state, new ChunkPos(x, z), context.heightAccessor(),
                                        context.structureTemplateManager(), Level.OVERWORLD,
                                        context.climateSampler()) != null) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }
}
