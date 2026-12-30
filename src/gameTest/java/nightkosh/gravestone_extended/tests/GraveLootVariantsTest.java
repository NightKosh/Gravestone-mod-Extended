package nightkosh.gravestone_extended.tests;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import nightkosh.gravestone.api.grave.EnumGraveMaterial;
import nightkosh.gravestone.helper.GraveGenerationHelper.EnumGraveTypeByEntity;
import nightkosh.gravestone_extended.helper.GraveInventoryHelper.GraveContentType;
import nightkosh.gravestone_extended.helper.GraveInventoryHelper.GraveCorpseContentType;
import nightkosh.gravestone_extended.loot.LootContextGrave;

import java.util.HashSet;
import java.util.Set;

import static nightkosh.gravestone_extended.tests.GraveLootIntegrationTest.roll;

final class GraveLootVariantsTest {
    private static final LootContextGrave ADVENTURER = new LootContextGrave(
            EnumGraveTypeByEntity.PLAYER_GRAVES, GraveContentType.ADVENTURER,
            EnumGraveMaterial.EMERALD, GraveCorpseContentType.BONES_AND_FLESH);

    static void checkEggs(GameTestHelper helper) {
        var level = helper.getLevel();
        var seen = new HashSet<String>();
        for (int i = 1; i <= 4096; i++) {
            var loot = roll(level, "other/eggs", ADVENTURER, i * 987654321L);
            helper.assertTrue(loot.size() == 1 && loot.getFirst().getCount() == 1, "Expected one egg");
            var egg = loot.getFirst();
            var id = BuiltInRegistries.ITEM.getKey(egg.getItem()).toString();
            if (!seen.add(id)) continue;

            var data = egg.get(DataComponents.ENTITY_DATA);
            helper.assertTrue(data != null && id.equals(BuiltInRegistries.ENTITY_TYPE.getKey(data.type()) + "_spawn_egg"),
                    "Wrong entity data for " + id);
            var mob = (Mob) data.type().create(level, EntityType.createDefaultStackConfig(level, egg, null),
                    helper.absolutePos(new BlockPos(0, 2, 0)), EntitySpawnReason.SPAWN_ITEM_USE, false, false);
            helper.assertTrue(mob != null && mob.isPersistenceRequired(), "Missing persistence for " + id);
            if (mob instanceof AbstractPiglin piglin) helper.assertTrue(!piglin.isConverting(), id);
            if (mob instanceof Hoglin hoglin) helper.assertTrue(!hoglin.isConverting(), id);
            mob.discard();
        }
        helper.assertTrue(seen.size() == 69, "Expected 69 egg types, got " + seen.size());
        helper.succeed();
    }

    static void checkCollectibles(GameTestHelper helper) {
        var potions = new HashSet<Holder<Potion>>();
        var records = new HashSet<String>();
        var trims = new HashSet<String>();
        var sherds = new HashSet<String>();
        for (int i = 1; i <= 1024; i++) {
            long seed = i * 987654321L;
            var bottles = roll(helper.getLevel(), "other/potions", ADVENTURER, seed);
            int count = bottles.stream().mapToInt(ItemStack::getCount).sum();
            helper.assertTrue(count >= 1 && count <= 3, "Wrong potion count " + count);
            var potion = bottles.getFirst().get(DataComponents.POTION_CONTENTS);
            helper.assertTrue(potion != null && potion.potion().isPresent() &&
                    bottles.stream().allMatch(s -> potion.equals(s.get(DataComponents.POTION_CONTENTS))), "Mixed potions");
            potions.add(potion.potion().get());
            collect(helper, seed, "records", "music_disc_", 1, records);
            collect(helper, seed, "armor_trims", "_armor_trim_smithing_template", 1, trims);
            collect(helper, seed, "pottery_sherds", "_pottery_sherd", 3, sherds);
        }
        helper.assertTrue(potions.size() == 18, "Potion types: " + potions.size());
        helper.assertTrue(records.size() == 23, "Disc types: " + records.size());
        helper.assertTrue(trims.size() == 18, "Trim types: " + trims.size());
        helper.assertTrue(sherds.size() == 23, "Sherd types: " + sherds.size());
        helper.succeed();
    }

    private static void collect(GameTestHelper helper, long seed, String table, String pattern, int max, Set<String> seen) {
        var loot = roll(helper.getLevel(), "other/" + table, ADVENTURER, seed);
        int count = loot.stream().mapToInt(ItemStack::getCount).sum();
        helper.assertTrue(count >= 1 && count <= max, table + " count: " + count);
        for (var stack : loot) {
            var id = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
            helper.assertTrue(id.contains(pattern), table + " contained " + id);
            seen.add(id);
        }
    }

    private static boolean isWorn(ItemStack stack) {
        // set_damage rounds damage down to whole durability points.
        return stack.getDamageValue() >= (int) (stack.getMaxDamage() * 0.7F);
    }

    static void checkEquipment(GameTestHelper helper) {
        var dog = new LootContextGrave(EnumGraveTypeByEntity.DOGS_GRAVES, GraveContentType.OTHER,
                EnumGraveMaterial.DIAMOND, GraveCorpseContentType.BONES_AND_FLESH);
        int armor = 0;
        for (int i = 1; i <= 256; i++) {
            long seed = i * 987654321L;
            for (var stack : roll(helper.getLevel(), "dog/items", dog, seed)) {
                if (stack.is(Items.WOLF_ARMOR)) {
                    armor++;
                    helper.assertTrue(!stack.has(DataComponents.DYED_COLOR) && isWorn(stack),
                            "Expected worn undyed wolf armor");
                }
            }
        }
        helper.assertTrue(armor > 0 && armor < 256, "Wolf armor should be optional");
        for (var type : new GraveContentType[]{GraveContentType.WORKER, GraveContentType.MINER, GraveContentType.WARRIOR}) {
            var grave = new LootContextGrave(EnumGraveTypeByEntity.PLAYER_GRAVES, type,
                    EnumGraveMaterial.STONE, GraveCorpseContentType.BONES_AND_FLESH);
            boolean copper = false;
            for (int i = 1; i <= 256; i++) {
                for (var stack : roll(helper.getLevel(), "grave", grave, i * 987654321L)) {
                    if (stack.isDamageableItem() && BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath().startsWith("copper_")) {
                        copper = true;
                        helper.assertTrue(isWorn(stack), "Insufficiently worn copper item: " + stack);
                    }
                }
            }
            helper.assertTrue(copper, "No copper equipment for " + type);
        }
        helper.succeed();
    }
}
