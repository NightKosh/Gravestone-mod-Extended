package nightkosh.gravestone_extended.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import nightkosh.gravestone.block.BlockGraveStone;
import nightkosh.gravestone.block_entity.GraveStoneBlockEntity;
import nightkosh.gravestone.helper.GraveGenerationHelper.EnumGraveTypeByEntity;
import nightkosh.gravestone_extended.ModGravestoneExtended;
import nightkosh.gravestone_extended.block.pile_of_bones.PileOfBones;
import nightkosh.gravestone_extended.core.GSEAttachments;
import nightkosh.gravestone_extended.core.GSEConfigs;
import nightkosh.gravestone_extended.core.GSEModInfo;
import nightkosh.gravestone_extended.helper.GraveInventoryHelper.GraveContentType;

import java.util.Optional;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public record SingleGraveFeature(boolean natural, EGraveVariant variant) implements Feature {
    private static final TagKey<Block> GRAVE_GROUND = TagKey.create(
            Registries.BLOCK, Identifier.fromNamespaceAndPath(GSEModInfo.ID, "single_grave_ground"));

    public static final MapCodec<SingleGraveFeature> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.BOOL.optionalFieldOf("natural", false)
                    .forGetter(SingleGraveFeature::natural),
            EGraveVariant.CODEC.optionalFieldOf("variant", EGraveVariant.NORMAL)
                    .forGetter(SingleGraveFeature::variant))
            .apply(instance, SingleGraveFeature::new));

    public SingleGraveFeature(boolean natural) {
        this(natural, EGraveVariant.NORMAL);
    }

    @Override
    public MapCodec<SingleGraveFeature> codec() {
        return CODEC;
    }

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource random, BlockPos origin) {
        if (natural) {
            return placeNaturalGrave(level, random, origin);
        } else {
            return placeGraveAt(level, random, origin);
        }
    }

    private boolean placeNaturalGrave(WorldGenLevel level, RandomSource random, BlockPos origin) {
        if (GSEConfigs.GENERATE_SINGLE_GRAVES.get() && level.getLevel()
                .dimension()
                .equals(Level.OVERWORLD)) {
            int cx = Math.floorDiv(origin.getX(), GravePlacement.CHUNK_SIZE);
            int cz = Math.floorDiv(origin.getZ(), GravePlacement.CHUNK_SIZE);
            if (GravePlacement.shouldPlace(level.getSeed(), cx, cz, GSEConfigs.SINGLE_GRAVE_GENERATION_CHANCE.get())) {
                int x = GravePlacement.x(level.getSeed(), cx, cz);
                int z = GravePlacement.z(level.getSeed(), cx, cz);
                var pos = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
                // Check the biome at the actual candidate, not the chunk origin.
                var biome = level.getBiome(pos);
                if (!biome.is(BiomeTags.IS_OCEAN) &&
                        (GSEConfigs.GENERATE_GRAVES_IN_MUSHROOM_BIOMES.get() || !biome.is(Biomes.MUSHROOM_FIELDS))) {
                    if (level.getBlockState(pos.below()).is(Blocks.SNOW)) {
                        pos = pos.below();
                    }
                    if (level.getBlockState(pos.below()).is(GRAVE_GROUND) &&
                            CatacombsPlacement.isOutsideCatacombs(level, pos)) {
                        return placeGraveAt(level, random, pos);
                    }
                }
            }
        }
        return false;
    }

    private boolean placeGraveAt(WorldGenLevel level, RandomSource random, BlockPos pos) {
        if (level.ensureCanWrite(pos) && level.isInsideBuildHeight(pos.getY())) {
            var previous = level.getBlockState(pos);
            var ground = level.getBlockState(pos.below());
            var previousFluid = previous.getFluidState();
            var groundFluid = ground.getFluidState();
            if (previous.canBeReplaced() &&
                    previousFluid.isEmpty() &&
                    groundFluid.isEmpty() &&
                    !ground.is(BlockTags.LEAVES) &&
                    ground.isFaceSturdy(level, pos.below(), Direction.UP)) {
                return createGrave(level, random, pos, previous);
            }
        }
        return false;
    }

    private boolean createGrave(WorldGenLevel level, RandomSource random, BlockPos pos, BlockState previous) {
        // Resolve once so the grave shape and loot always refer to the same entity type.
        var selectedVariant = variant.resolve(random);
        var entityPool = selectedVariant == EGraveVariant.OPENED ?
                EnumGraveTypeByEntity.HUMAN_GRAVES :
                EnumGraveTypeByEntity.ALL_GRAVES;
        var generated = GeneratedGrave.create(level, random, pos, entityPool,
                Optional.empty(), level.getBlockState(pos.below()));
        var state = generated.state();
        var facing = state.getValue(BlockGraveStone.FACING);
        boolean opened = selectedVariant == EGraveVariant.OPENED;
        if (state.canSurvive(level, pos) &&
                (!opened || OpenedGravePlacement.canPlace(level, pos, facing, GRAVE_GROUND))) {
            return placeGenerated(level, pos, previous, generated, opened, Optional.empty(), false);
        }
        return false;
    }

    public static boolean placeGraveyardGrave(WorldGenLevel level, BlockPos pos, Direction facing,
            RandomSource random, BlockPos center) {
        var previous = level.getBlockState(pos);
        var ground = level.getBlockState(pos.below());
        if (!previous.canBeReplaced() ||
                !previous.getFluidState().isEmpty() ||
                !ground.getFluidState().isEmpty() ||
                !ground.isFaceSturdy(level, pos.below(), Direction.UP)) {
            return false;
        }
        var generated = GeneratedGrave.create(level, random, pos, EnumGraveTypeByEntity.HUMAN_GRAVES,
                Optional.of(facing), ground, GraveContentType.JUNK);
        return generated.state().canSurvive(level, pos) &&
                placeGenerated(level, pos, previous, generated, false, Optional.of(center), true);
    }

    public static boolean placeInStructure(ServerLevel level, BlockPos pos, Direction facing,
            EnumGraveTypeByEntity pool, GraveContentType content, BlockPos center) {
        var previous = level.getBlockState(pos);
        if (!previous.isAir() && !previous.is(Blocks.COBWEB) && !(previous.getBlock() instanceof PileOfBones)) {
            return false;
        }
        // Graves normally requires shovel terrain. Catacombs use solid stone and brick shelves.
        var below = pos.below();
        var ground = level.getBlockState(below);
        if (!ground.isFaceSturdy(level, below, Direction.UP)) {
            return false;
        }
        // Match the structure processor without consuming the room's layout or decoration random stream.
        var random = RandomSource.create(level.getSeed())
                .forkPositional()
                .at(pos);
        var generated = GeneratedGrave.create(level, random, pos, pool, Optional.of(facing), ground, content);
        return placeGenerated(level, pos, previous, generated, false, Optional.of(center), true);
    }

    private static boolean placeGenerated(WorldGenLevel level, BlockPos pos, BlockState previous,
            GeneratedGrave generated, boolean opened, Optional<BlockPos> groupCenter, boolean inStructure) {
        var state = generated.state();
        var facing = state.getValue(BlockGraveStone.FACING);
        if (level.setBlock(pos, state, Block.UPDATE_CLIENTS)) {
            if (level.getBlockEntity(pos) instanceof GraveStoneBlockEntity grave) {
                if (opened && !OpenedGravePlacement.place(level, pos, facing)) {
                    level.setBlock(pos, previous, Block.UPDATE_CLIENTS);
                    return false;
                }
                generated.fill(grave);
                groupCenter.ifPresent(center -> grave.setData(GSEAttachments.GRAVE_GROUP_CENTER.get(), center));
                level.getChunk(pos).markUnsaved();
                if (level instanceof ServerLevel server) {
                    grave.setChanged();
                    server.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
                }
                if (!inStructure) {
                    ModGravestoneExtended.LOGGER.info("Grave pos {}", pos.toShortString());
                }
                return true;
            } else {
                level.setBlock(pos, previous, Block.UPDATE_CLIENTS);
            }
        }
        return false;
    }

//TODO Old code
//    protected static boolean noAnyInRange(int x, int z) {
//        for (ChunkPos position : structuresList) {
//            if (position.x > x - RANGE && position.x < x + RANGE
//                    && position.z > z - RANGE && position.z < z + RANGE) {
//                return false;
//            }
//        }
//
//        for (ChunkPos position : CatacombsGenerator.getStructuresList()) {
//            if (position.x > x - CatacombsGenerator.CATACOMBS_RANGE && position.x < x + CatacombsGenerator.CATACOMBS_RANGE
//                    && position.z > z - CatacombsGenerator.CATACOMBS_RANGE && position.z < z + CatacombsGenerator.CATACOMBS_RANGE) {
//                return false;
//            }
//        }
//
//        return true;
//    }
}
