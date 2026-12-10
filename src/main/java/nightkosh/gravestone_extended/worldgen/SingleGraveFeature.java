package nightkosh.gravestone_extended.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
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
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import nightkosh.gravestone.api.grave.EnumGraveMaterial;
import nightkosh.gravestone.api.grave.EnumGraveType;
import nightkosh.gravestone.block.BlockGraveStone;
import nightkosh.gravestone.block.FlowerType;
import nightkosh.gravestone.block_entity.GraveStoneBlockEntity;
import nightkosh.gravestone.core.GSBlocks;
import nightkosh.gravestone.helper.GraveGenerationHelper.EnumGraveTypeByEntity;
import nightkosh.gravestone_extended.ModGravestoneExtended;
import nightkosh.gravestone_extended.core.GSEConfigs;
import nightkosh.gravestone_extended.core.ModInfo;
import nightkosh.gravestone_extended.helper.GraveGenerationHelper;
import nightkosh.gravestone_extended.helper.GraveInventoryHelper;
import nightkosh.gravestone_extended.loot.LootContextGrave;
import nightkosh.gravestone_extended.core.GSEGraveLoot;
import nightkosh.gravestone_extended.core.GSLootTables;

import java.util.Arrays;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public record SingleGraveFeature(boolean natural, GraveVariant variant) implements Feature {
    private static final TagKey<Block> GRAVE_GROUND = TagKey.create(
            Registries.BLOCK, Identifier.fromNamespaceAndPath(ModInfo.ID, "single_grave_ground"));

    public static final MapCodec<SingleGraveFeature> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.BOOL.optionalFieldOf("natural", false)
                    .forGetter(SingleGraveFeature::natural),
            GraveVariant.CODEC.optionalFieldOf("variant", GraveVariant.NORMAL)
                    .forGetter(SingleGraveFeature::variant)
    ).apply(instance, SingleGraveFeature::new));

    public SingleGraveFeature(boolean natural) {
        this(natural, GraveVariant.NORMAL);
    }

    private static final EnumGraveType[] HUMAN_TYPES = {EnumGraveType.GRAVE_STONE,
            EnumGraveType.GRAVE_PLATE, EnumGraveType.CROSS, EnumGraveType.OBELISK, EnumGraveType.CELTIC_CROSS};
    // One in four eligible graves receives a flower, as in the old generation code.
    private static final int FLOWER_CHANCE_DENOMINATOR = 4;
    private static final FlowerType[] FLOWERS = Arrays.stream(FlowerType.values())
            .filter(flower -> flower != FlowerType.NONE)
            .toArray(FlowerType[]::new);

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
                    if (level.getBlockState(pos.below())
                            .is(Blocks.SNOW)) {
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
            if (previous.canBeReplaced() && previousFluid.isEmpty()
                    && groundFluid.isEmpty() && !ground.is(BlockTags.LEAVES)
                    && ground.isFaceSturdy(level, pos.below(), Direction.UP)) {
                return createGrave(level, random, pos, previous);
            }
        }
        return false;
    }

    private boolean createGrave(WorldGenLevel level, RandomSource random, BlockPos pos, BlockState previous) {
        // Resolve once so the grave shape and loot always refer to the same entity type.
        var selectedVariant = variant.resolve(random);
        var entityPool = selectedVariant == GraveVariant.OPENED ?
                EnumGraveTypeByEntity.HUMAN_GRAVES :
                EnumGraveTypeByEntity.ALL_GRAVES;
        var graveTypeByEntity = GraveGenerationHelper.resolveGraveType(entityPool, random);
        var profile = GraveInventoryHelper.getRandomContentType(graveTypeByEntity, random);
        var material = GraveInventoryHelper.getContentMaterial(graveTypeByEntity, profile, random);
        if (material == EnumGraveMaterial.STONE && level.getBiome(pos).is(Biomes.DESERT)) {
            material = EnumGraveMaterial.SANDSTONE;
        }
        var corpseType = GraveInventoryHelper.getRandomCorpseContentType(graveTypeByEntity, material, random);
        var graveContext = new LootContextGrave(graveTypeByEntity, profile, material, corpseType);
        var type = getGraveType(graveTypeByEntity, random);
        var state = GSBlocks.getGraveBlock(type, material)
                .defaultBlockState()
                .setValue(BlockGraveStone.FACING, Direction.Plane.HORIZONTAL.getRandomDirection(random));
        var facing = state.getValue(BlockGraveStone.FACING);
        boolean opened = selectedVariant == GraveVariant.OPENED;
        if (state.canSurvive(level, pos) &&
                (!opened || OpenedGravePlacement.canPlace(level, pos, facing, GRAVE_GROUND))) {
            // Roll once using the worldgen random source. Graves persists the resulting inventory.
            var key = ResourceKey.create(Registries.LOOT_TABLE, GSLootTables.GRAVE);
            var params = new LootParams.Builder(level.getLevel())
                    .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                    .withParameter(LootContextGrave.KEY, graveContext)
                    .create(GSEGraveLoot.GRAVE.get());
            var items = level.getLevel()
                    .getServer()
                    .reloadableRegistries()
                    .getLootTable(key)
                    .getRandomItems(params, random);
            var name = GraveNames.getRandomName(level.getLevel()
                    .getServer(), graveTypeByEntity, random);
            var message = GraveDeathMessage.create(level.registryAccess(), random, name);
            state = state.setValue(BlockGraveStone.FLOWER, getRandomFlower(level.getBlockState(pos.below()), random));
            if (level.setBlock(pos, state, Block.UPDATE_CLIENTS)) {
                if (level.getBlockEntity(pos) instanceof GraveStoneBlockEntity grave) {
                    if (opened && !OpenedGravePlacement.place(level, pos, facing)) {
                        level.setBlock(pos, previous, Block.UPDATE_CLIENTS);
                        return false;
                    }
                    String json = ComponentSerialization.CODEC.encodeStart(JsonOps.INSTANCE, message)
                            .getOrThrow()
                            .toString();
                    grave.setOwner("");
                    grave.setDeathMessageJson(json);
                    grave.setAge(0);
                    // setItems applies death-drop penalties and uses an unseeded shuffle; worldgen loot must bypass it.
                    grave.getInventory().setAdditionalItems(items);
                    level.getChunk(pos).markUnsaved();
                    if (level instanceof ServerLevel server) {
                        grave.setChanged();
                        server.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
                    }
                    ModGravestoneExtended.LOGGER.info("Grave pos {}", pos.toShortString());
                    return true;
                } else {
                    level.setBlock(pos, previous, Block.UPDATE_CLIENTS);
                }
            }
        }
        return false;
    }

    private FlowerType getRandomFlower(BlockState ground, RandomSource random) {
        // Match Graves' flower ground rule using WorldGenLevel data, without requiring an existing block entity.
        boolean suitableGround = ground.is(BlockTags.DIRT) || ground.getBlock() instanceof FarmlandBlock;
        if (suitableGround && FLOWERS.length > 0 && random.nextInt(FLOWER_CHANCE_DENOMINATOR) == 0) {
            return FLOWERS[random.nextInt(FLOWERS.length)];
        } else {
            return FlowerType.NONE;
        }
    }

    private EnumGraveType getGraveType(EnumGraveTypeByEntity type, RandomSource random) {
        return switch (type) {
            case PLAYER_GRAVES -> HUMAN_TYPES[random.nextInt(HUMAN_TYPES.length)];
            case VILLAGERS_GRAVES -> EnumGraveType.VILLAGER_GRAVE_STONE;
            case DOGS_GRAVES -> EnumGraveType.DOG_GRAVE_STONE;
            case CATS_GRAVES -> EnumGraveType.CAT_GRAVE_STONE;
            case HORSE_GRAVES -> EnumGraveType.HORSE_GRAVE_STONE;
            default -> EnumGraveType.GRAVE_STONE;
        };
    }
// Old code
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
