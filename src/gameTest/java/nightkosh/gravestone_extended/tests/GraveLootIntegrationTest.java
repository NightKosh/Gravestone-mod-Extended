package nightkosh.gravestone_extended.tests;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import nightkosh.gravestone.api.grave.EnumGraveMaterial;
import nightkosh.gravestone.api.grave.GraveLoot;
import nightkosh.gravestone.helper.GraveGenerationHelper.EnumGraveTypeByEntity;
import nightkosh.gravestone_extended.core.GSEGraveLoot;
import nightkosh.gravestone_extended.core.GSEAttachments;
import nightkosh.gravestone_extended.core.GSEItems;
import nightkosh.gravestone_extended.core.GSELootTables;
import nightkosh.gravestone_extended.loot.LootContextGrave;
import nightkosh.gravestone_extended.helper.GraveInventoryHelper;
import nightkosh.gravestone_extended.helper.GraveInventoryHelper.GraveContentType;
import nightkosh.gravestone_extended.helper.GraveInventoryHelper.GraveCorpseContentType;
import nightkosh.gravestone_extended.worldgen.SingleGraveFeature;
import nightkosh.gravestone.block_entity.GraveStoneBlockEntity;
import nightkosh.gravestone.block.BlockGraveStone;
import nightkosh.gravestone.block.FlowerType;

import java.util.ArrayList;
import java.util.List;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public class GraveLootIntegrationTest {
    static void checkComposition(GameTestHelper helper) {
        var level = helper.getLevel();
        var human = new LootContextGrave(EnumGraveTypeByEntity.PLAYER_GRAVES, GraveContentType.JUNK,
                EnumGraveMaterial.STONE, GraveCorpseContentType.BONES_AND_FLESH);
        checkRemains(helper, human, 1, 4, 3, 0);
        checkRemains(helper, animalBones(EnumGraveTypeByEntity.DOGS_GRAVES), 1, 3, 2, 0);
        checkRemains(helper, animalBones(EnumGraveTypeByEntity.CATS_GRAVES), 1, 2, 2, 0);
        checkRemains(helper, animalBones(EnumGraveTypeByEntity.HORSE_GRAVES), 2, 5, 4, 2);

        var corpse = new LootContextGrave(human.entityType(), human.contentType(), human.material(),
                GraveCorpseContentType.CORPSE);
        var humanCorpse = roll(level, "grave", corpse, 1);
        helper.assertTrue(humanCorpse.size() == 1 && humanCorpse.getFirst().is(GSEItems.CORPSE_VILLAGER),
                "Human grave must contain a villager corpse instead of bones");
        var skull = new LootContextGrave(human.entityType(), human.contentType(), human.material(),
                GraveCorpseContentType.SKULL_BONES_AND_FLESH);
        checkRemains(helper, skull, 1, 4, 3, 0);

        var warrior = new LootContextGrave(human.entityType(), GraveContentType.WARRIOR,
                EnumGraveMaterial.DIAMOND, GraveCorpseContentType.CORPSE);
        var warriorLoot = roll(level, "grave", warrior, 12);
        helper.assertTrue(warriorLoot.stream().anyMatch(stack -> (stack.is(Items.DIAMOND_SWORD) || stack.is(Items.DIAMOND_SPEAR))
                && stack.getDamageValue() > 0), "Warrior melee weapon tier/damage not applied");
        var dog = new LootContextGrave(EnumGraveTypeByEntity.DOGS_GRAVES, GraveContentType.OTHER,
                EnumGraveMaterial.DIAMOND, GraveCorpseContentType.CORPSE);
        var dogLoot = roll(level, "grave", dog, 1);
        helper.assertTrue(dogLoot.stream()
                .anyMatch(stack -> stack.is(GSEItems.CORPSE_DOG)), "Missing dog corpse");
        helper.assertTrue(dogLoot.stream().anyMatch(stack -> stack.is(Items.LEAD)), "Missing dog lead");
        helper.assertTrue(dogLoot.stream().anyMatch(stack -> stack.is(Items.NAME_TAG)), "Missing dog name tag");
        var horse = new LootContextGrave(EnumGraveTypeByEntity.HORSE_GRAVES, GraveContentType.OTHER,
                EnumGraveMaterial.GOLD, GraveCorpseContentType.CORPSE);
        helper.assertTrue(roll(level, "grave", horse, 1).stream()
                .anyMatch(stack -> stack.is(Items.GOLDEN_HORSE_ARMOR)), "Horse material condition not applied");

        var potions = roll(level, "other/potions", human, 1);
        helper.assertTrue(!potions.isEmpty() && potions.stream()
                .allMatch(stack -> stack.has(DataComponents.POTION_CONTENTS)), "Potion data not migrated");
        var books = roll(level, "player/treasury", human, 1);
        helper.assertTrue(!books.isEmpty(), "Treasury table failed");

        // Every combination must evaluate without missing context parameters or invalid item data.
        var types = List.of(EnumGraveTypeByEntity.PLAYER_GRAVES, EnumGraveTypeByEntity.VILLAGERS_GRAVES,
                EnumGraveTypeByEntity.DOGS_GRAVES, EnumGraveTypeByEntity.CATS_GRAVES, EnumGraveTypeByEntity.HORSE_GRAVES);
        var remains = List.of(GraveCorpseContentType.EMPTY, GraveCorpseContentType.CORPSE,
                GraveCorpseContentType.BONES_AND_FLESH, GraveCorpseContentType.SKULL_BONES_AND_FLESH);
        for (var entity : types) {
            var expectedCorpse = switch (entity) {
                case DOGS_GRAVES -> GSEItems.CORPSE_DOG;
                case CATS_GRAVES -> GSEItems.CORPSE_CAT;
                case HORSE_GRAVES -> GSEItems.CORPSE_HORSE;
                default -> GSEItems.CORPSE_VILLAGER;
            };
            var corpseContext = new LootContextGrave(entity, GraveContentType.JUNK,
                    EnumGraveMaterial.STONE, GraveCorpseContentType.CORPSE);
            var corpseLoot = roll(level, "grave", corpseContext, 1234);
            var corpses = corpseLoot.stream()
                    .filter(stack -> stack.is(expectedCorpse))
                    .toList();
            helper.assertTrue(corpses.size() == 1 && corpses.getFirst().getCount() == 1,
                    "Expected exactly one corpse for " + entity);
            helper.assertTrue(!corpses.getFirst().has(DataComponents.CUSTOM_DATA),
                    "Generated corpses must not have internal mob data");
            helper.assertTrue(corpseLoot.stream()
                    .noneMatch(stack -> stack.is(Items.BONE) || stack.is(Items.ROTTEN_FLESH)),
                    "Corpse and bones must not be generated together");
            for (var profile : GraveContentType.values()) {
                for (var material : EnumGraveMaterial.values()) {
                    for (var body : remains) {
                        var context = new LootContextGrave(entity, profile, material, body);
                        var first = roll(level, "grave", context, 1234);
                        var data = LootContextGrave.CODEC.encodeStart(NbtOps.INSTANCE, context)
                                .getOrThrow().asCompound().orElseThrow();
                        var loot = new GraveLoot(GSELootTables.GRAVE, 1234, data);
                        var saved = GraveLoot.CODEC.encodeStart(NbtOps.INSTANCE, loot).getOrThrow();
                        var loaded = GraveLoot.CODEC.parse(NbtOps.INSTANCE, saved).getOrThrow();
                        helper.assertTrue(context.equals(LootContextGrave.CODEC.parse(NbtOps.INSTANCE,
                                loaded.context()).getOrThrow()), "Context changed after saving " + context);
                        var second = loaded.generate(level, BlockPos.ZERO).orElseThrow();
                        helper.assertTrue(first.size() == second.size(), "Deferred loot size differs for " + context);
                        for (int i = 0; i < first.size(); i++) {
                            helper.assertTrue(ItemStack.matches(first.get(i), second.get(i)), "Deferred loot differs for " + context + " at slot " + i);
                        }
                    }
                }
            }
        }
        var random = RandomSource.create(12);
        for (int i = 0; i < 1000; i++) {
            var body = GraveInventoryHelper.getRandomCorpseContentType(
                    EnumGraveTypeByEntity.DOGS_GRAVES, EnumGraveMaterial.DIAMOND, random);
            helper.assertTrue(body == GraveCorpseContentType.CORPSE || body == GraveCorpseContentType.BONES_AND_FLESH,
                    "Animal remains must not select unsupported skulls");
        }
        var pos = helper.absolutePos(new BlockPos(0, 1, 0));
        level.setBlockAndUpdate(pos.below(), Blocks.DIRT.defaultBlockState());
        var feature = new SingleGraveFeature(false);
        int decoratedGraves = 0;
        for (int i = 0; i < 200; i++) {
            level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
            helper.assertTrue(feature.place(level, level.getChunkSource()
                    .getGenerator(), random, pos), "Manual grave placement failed");
            helper.assertTrue(level.getBlockEntity(pos) instanceof GraveStoneBlockEntity generatedGrave &&
                    generatedGrave.isSpawner() &&
                    !generatedGrave.hasData(nightkosh.gravestone_extended.core.GSEAttachments.GRAVE_GROUP_CENTER.get()),
                    "Missing or grouped standalone grave at " + pos);
            if (level.getBlockState(pos)
                    .getValue(BlockGraveStone.FLOWER) != FlowerType.NONE) {
                decoratedGraves++;
            }
            if (i == 0) {
                checkDeferredLoot(helper, (GraveStoneBlockEntity) level.getBlockEntity(pos));
            }
        }
        helper.assertTrue(decoratedGraves > 0 && decoratedGraves < 200,
                "Dirt must allow both decorated and undecorated graves");
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(pos.below(), Blocks.SAND.defaultBlockState());
        for (int i = 0; i < 100; i++) {
            level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
            helper.assertTrue(feature.place(level, level.getChunkSource()
                    .getGenerator(), random, pos), "Grave placement on sand failed");
            helper.assertTrue(level.getBlockState(pos)
                    .getValue(BlockGraveStone.FLOWER) == FlowerType.NONE, "Flowers must not grow on sand");
        }
        helper.succeed();
    }

    static boolean hasPendingLoot(GraveStoneBlockEntity grave) {
        var tag = grave.saveWithoutMetadata(grave.getLevel().registryAccess());
        if (grave.isEmpty() || tag.contains("Items") || !tag.contains("GraveLoot")) {
            return false;
        }
        var loot = GraveLoot.CODEC.parse(NbtOps.INSTANCE, tag.getCompound("GraveLoot").orElseThrow()).getOrThrow();
        return GSELootTables.GRAVE.equals(loot.table()) &&
                LootContextGrave.CODEC.parse(NbtOps.INSTANCE, loot.context()).isSuccess();
    }

    private static void checkDeferredLoot(GameTestHelper helper, GraveStoneBlockEntity grave) {
        var level = helper.getLevel();
        var pos = grave.getBlockPos();
        var tag = grave.saveWithFullMetadata(level.registryAccess());
        helper.assertTrue(!grave.isEmpty() && !tag.contains("Items") && tag.contains("GraveLoot"),
                "Unopened grave must keep its loot table without generating items");
        var loot = GraveLoot.CODEC.parse(NbtOps.INSTANCE, tag.getCompound("GraveLoot").orElseThrow()).getOrThrow();
        var context = LootContextGrave.CODEC.parse(NbtOps.INSTANCE, loot.context()).getOrThrow();
        var expected = roll(level, "grave", context, loot.seed());
        var loaded = (GraveStoneBlockEntity) BlockEntity.loadStatic(pos, grave.getBlockState(), tag, level.registryAccess());
        loaded.setLevel(level);
        helper.assertTrue(!loaded.isEmpty() && loaded.getInventory().getGraveContent().isEmpty(),
                "Loading a grave must not generate items");

        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        loaded.createMenu(1, player.getInventory(), player);
        var items = loaded.getInventory().getGraveContent();
        helper.assertTrue(!expected.isEmpty() && items.size() == expected.size(), "Unexpected grave loot size");
        for (int i = 0; i < items.size(); i++) {
            helper.assertTrue(ItemStack.matches(items.get(i), expected.get(i)), "Unexpected grave loot");
        }
        var opened = loaded.saveWithFullMetadata(level.registryAccess());
        helper.assertTrue(!opened.contains("GraveLoot") && opened.contains("Items"), "Loot table still present");
        items.clear();
        loaded.createMenu(2, player.getInventory(), player);
        helper.assertTrue(loaded.isEmpty(), "Reopening an empty grave generated more loot");

        // Break the original, unopened grave with the same seed.
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        var missing = new ArrayList<>(expected);
        for (var drop : level.getEntitiesOfClass(ItemEntity.class, new AABB(pos))) {
            for (int i = 0; i < missing.size(); i++) {
                if (ItemStack.matches(missing.get(i), drop.getItem())) {
                    missing.remove(i);
                    break;
                }
            }
        }
        helper.assertTrue(missing.isEmpty(), "Missing loot from unopened grave: " + missing);
    }

    private static LootContextGrave animalBones(EnumGraveTypeByEntity type) {
        return new LootContextGrave(type, GraveContentType.OTHER, EnumGraveMaterial.STONE,
                GraveCorpseContentType.BONES_AND_FLESH);
    }

    private static void checkRemains(GameTestHelper helper, LootContextGrave context,
                                     int minBones, int maxBones, int maxFlesh, int maxLeather) {
        boolean foundDryBones = false;
        boolean foundNoLeather = false;
        for (int seed = 1; seed <= 128; seed++) {
            int bones = 0, flesh = 0, leather = 0, heads = 0;
            for (var stack : roll(helper.getLevel(), "grave", context, seed * 987654321L)) {
                helper.assertTrue(!stack.isEmpty(), "Empty stack in grave loot");
                if (stack.is(Items.BONE)) bones += stack.getCount();
                else if (stack.is(Items.ROTTEN_FLESH)) flesh += stack.getCount();
                else if (stack.is(Items.LEATHER)) leather += stack.getCount();
                else if (stack.is(Items.SKELETON_SKULL) || stack.is(Items.ZOMBIE_HEAD)) heads += stack.getCount();
                else helper.assertTrue(context.contentType() != GraveContentType.JUNK, "Unexpected junk loot");
            }
            helper.assertTrue(bones >= minBones && bones <= maxBones && flesh <= maxFlesh && leather <= maxLeather,
                    "Invalid remains for " + context.entityType());
            helper.assertTrue(heads == (context.corpseType() == GraveCorpseContentType.SKULL_BONES_AND_FLESH ? 1 : 0),
                    "Wrong head count");
            foundDryBones |= flesh == 0;
            foundNoLeather |= leather == 0;
        }
        helper.assertTrue(foundDryBones && foundNoLeather, "Flesh and leather must be optional");
    }

    static List<ItemStack> roll(ServerLevel level, String path, LootContextGrave grave, long seed) {
        var key = ResourceKey.create(Registries.LOOT_TABLE,
                Identifier.fromNamespaceAndPath("gravestone_extended", "graves/" + path));
        var params = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, Vec3.ZERO)
                .withParameter(LootContextGrave.KEY, grave)
                .create(GSEGraveLoot.GRAVE.get());
        return level.getServer()
                .reloadableRegistries()
                .getLootTable(key)
                .getRandomItems(params, RandomSource.create(seed));
    }
}
