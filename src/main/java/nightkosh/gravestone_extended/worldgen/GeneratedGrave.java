package nightkosh.gravestone_extended.worldgen;

import com.mojang.serialization.JsonOps;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.state.BlockState;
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
import nightkosh.gravestone_extended.helper.GraveGenerationHelper;
import nightkosh.gravestone_extended.helper.GraveInventoryHelper;
import nightkosh.gravestone_extended.helper.GraveInventoryHelper.GraveContentType;
import nightkosh.gravestone_extended.loot.LootContextGrave;
import nightkosh.gravestone_extended.core.GSEGraveLoot;
import nightkosh.gravestone_extended.core.GSELootTables;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import net.minecraft.world.item.ItemStack;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
record GeneratedGrave(BlockState state, String messageJson, List<ItemStack> items) {

    private static final EnumGraveType[] HUMAN_TYPES = {EnumGraveType.GRAVE_STONE,
            EnumGraveType.GRAVE_PLATE, EnumGraveType.CROSS, EnumGraveType.OBELISK, EnumGraveType.CELTIC_CROSS};
    // One in four eligible graves receives a flower, as in the old generation code.
    private static final int FLOWER_CHANCE_DENOMINATOR = 4;
    private static final FlowerType[] FLOWERS = Arrays.stream(FlowerType.values())
            .filter(flower -> flower != FlowerType.NONE)
            .toArray(FlowerType[]::new);

    static GeneratedGrave create(WorldGenLevel level, RandomSource random, BlockPos pos,
            EnumGraveTypeByEntity entityPool, Optional<Direction> fixedFacing, BlockState ground) {
        return create(level, random, pos, entityPool, fixedFacing, ground, GraveContentType.RANDOM);
    }

    static GeneratedGrave create(WorldGenLevel level, RandomSource random, BlockPos pos,
            EnumGraveTypeByEntity entityPool, Optional<Direction> fixedFacing, BlockState ground,
            GraveContentType content) {
        var graveTypeByEntity = GraveGenerationHelper.resolveGraveType(entityPool, random);
        var profile = content == GraveContentType.RANDOM ?
                GraveInventoryHelper.getRandomContentType(graveTypeByEntity, random) :
                content;
        var material = GraveInventoryHelper.getContentMaterial(graveTypeByEntity, profile, random);
        if (material == EnumGraveMaterial.STONE && level.getBiome(pos).is(Biomes.DESERT)) {
            material = EnumGraveMaterial.SANDSTONE;
        }
        var corpseType = GraveInventoryHelper.getRandomCorpseContentType(graveTypeByEntity, material, random);
        var graveContext = new LootContextGrave(graveTypeByEntity, profile, material, corpseType);
        var type = getGraveType(graveTypeByEntity, random);
        var state = GSBlocks.getGraveBlock(type, material)
                .defaultBlockState()
                .setValue(BlockGraveStone.FACING, fixedFacing.orElseGet(() -> Direction.Plane.HORIZONTAL.getRandomDirection(random)));
        // Roll once using the worldgen random source. Graves persists the resulting inventory.
        var key = ResourceKey.create(Registries.LOOT_TABLE, GSELootTables.GRAVE);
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
        state = state.setValue(BlockGraveStone.FLOWER, getRandomFlower(ground, random));
        var json = ComponentSerialization.CODEC.encodeStart(JsonOps.INSTANCE, message)
                .getOrThrow()
                .toString();
        return new GeneratedGrave(state, json, items);
    }

    void fill(GraveStoneBlockEntity grave) {
        grave.setSpawner(true);
        grave.setOwner("");
        grave.setDeathMessageJson(messageJson);
        grave.setAge(0);
        // Bypass death-drop penalties and the unseeded shuffle in setItems.
        grave.getInventory().setAdditionalItems(items);
    }

    private static FlowerType getRandomFlower(BlockState ground, RandomSource random) {
        // Match Graves' flower ground rule using WorldGenLevel data, without requiring an existing block entity.
        boolean suitableGround = ground.is(BlockTags.DIRT) || ground.getBlock() instanceof FarmlandBlock;
        if (suitableGround && FLOWERS.length > 0 && random.nextInt(FLOWER_CHANCE_DENOMINATOR) == 0) {
            return FLOWERS[random.nextInt(FLOWERS.length)];
        } else {
            return FlowerType.NONE;
        }
    }

    private static EnumGraveType getGraveType(EnumGraveTypeByEntity type, RandomSource random) {
        return switch (type) {
            case PLAYER_GRAVES -> HUMAN_TYPES[random.nextInt(HUMAN_TYPES.length)];
            case VILLAGERS_GRAVES -> EnumGraveType.VILLAGER_GRAVE_STONE;
            case DOGS_GRAVES -> EnumGraveType.DOG_GRAVE_STONE;
            case CATS_GRAVES -> EnumGraveType.CAT_GRAVE_STONE;
            case HORSE_GRAVES -> EnumGraveType.HORSE_GRAVE_STONE;
            default -> EnumGraveType.GRAVE_STONE;
        };
    }

}
