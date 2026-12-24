package nightkosh.gravestone_extended.tests;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.crafting.BrewingInput;
import net.minecraft.world.item.crafting.BrewingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public final class BrewingIntegrationTest {
    // One tick starts brewing, then vanilla blaze powder takes 400 ticks to finish.
    private static final int BREWING_TICKS = 401;

    // Independent expectations: changes to recipe JSON must not silently change the test oracle.
    private enum Case {
        HUNGER("hunger", "minecraft:awkward", "minecraft:rotten_flesh"),
        ENDURANCE("endurance", "gravestone_extended:hunger", "minecraft:honeycomb"),
        BLEEDING("bleeding", "minecraft:awkward", "advanced_fishing:piranha"),
        BLINDNESS("blindness", "minecraft:awkward", "advanced_fishing:spookyfin"),
        BLIZZARD("blizzard", "minecraft:freezing", "advanced_fishing:glacier_anchovy"),
        BONE_SKIN("bone_skin", "gravestone_extended:rust", "advanced_fishing:bone_fish"),
        CALL_OF_THE_ABYSS("call_of_the_abyss", "minecraft:awkward", "advanced_fishing:angler_fish"),
        FLAMES("flames", "minecraft:awkward", "advanced_fishing:magma_jellyfish"),
        GRAVEYARD_RECALL("graveyard_recall", "gravestone_extended:recall", null),
        INFERNO("inferno", "gravestone_extended:flames", "advanced_fishing:flarefin_koi"),
        LEVITATION("levitation", "minecraft:awkward", "advanced_fishing:chorus_koi"),
        NAUSEA("nausea", "minecraft:awkward", "advanced_fishing:blue_jellyfish"),
        PURIFICATION("purification", "minecraft:awkward", "advanced_fishing:golden_koi"),
        RECALL("recall", "minecraft:awkward", "advanced_fishing:specular_snapper"),
        RESISTANCE("resistance", "minecraft:awkward", "advanced_fishing:cave_trout"),
        RUST("rust", "minecraft:awkward", "advanced_fishing:green_jellyfish"),
        WITHER("wither", "minecraft:awkward", "advanced_fishing:withered_crucian");

        private final String output;
        private final String input;
        private final String reagent;

        Case(String output, String input, String reagent) {
            this.output = output;
            this.input = input;
            this.reagent = reagent;
        }
    }

    public static void check(GameTestHelper helper) {
        var level = helper.getLevel();
        var recipes = level.recipeAccess();
        var expectedIds = Arrays.stream(Case.values())
                .map(test -> Identifier.fromNamespaceAndPath("gravestone_extended", "brewing/" + test.output))
                .collect(Collectors.toSet());
        var actualIds = recipes.getRecipes()
                .stream()
                .filter(holder -> holder.value() instanceof BrewingRecipe)
                .map(holder -> holder.id().identifier())
                .filter(id -> id.getNamespace().equals("gravestone_extended"))
                .collect(Collectors.toSet());
        helper.assertTrue(actualIds.equals(expectedIds),
                "Brewing coverage mismatch: expected " + expectedIds + ", loaded " + actualIds);

        for (var test : Case.values()) {
            var id = Identifier.fromNamespaceAndPath("gravestone_extended", "brewing/" + test.output);
            var holder = recipes.byKey(ResourceKey.create(Registries.RECIPE, id))
                    .orElseThrow();
            var recipe = (BrewingRecipe) holder.value();
            var input = potion(helper, test.input);
            var output = potion(helper, "gravestone_extended:" + test.output);
            for (var reagent : reagents(helper, test)) {
                var brewingInput = new BrewingInput(input, reagent);
                helper.assertTrue(recipe.matches(brewingInput, level), id + ": valid ingredients rejected");
                var selected = recipes.getRecipeFor(RecipeType.BREWING, brewingInput, level);
                helper.assertTrue(selected.isPresent() && selected.get().id().equals(holder.id()),
                        id + ": missing or shadowed by another recipe");
                helper.assertTrue(ItemStack.isSameItemSameComponents(recipe.assemble(brewingInput), output),
                        id + ": wrong output components");
                helper.assertTrue(!recipe.matches(new BrewingInput(potion(helper, "minecraft:water"), reagent)),
                        id + ": accepts water instead of required base potion");
                helper.assertTrue(!recipe.matches(new BrewingInput(input, new ItemStack(Items.COBBLESTONE))),
                        id + ": accepts unrelated reagent");
                helper.assertTrue(!recipe.matches(new BrewingInput(ItemStack.EMPTY, reagent)),
                        id + ": accepts empty input");
                helper.assertTrue(!recipe.matches(new BrewingInput(input, ItemStack.EMPTY)),
                        id + ": accepts empty reagent");
                for (var bottle : List.of(Items.SPLASH_POTION, Items.LINGERING_POTION, Items.GLASS_BOTTLE)) {
                    var wrongBottle = new ItemStack(bottle);
                    wrongBottle.set(DataComponents.POTION_CONTENTS, input.get(DataComponents.POTION_CONTENTS));
                    helper.assertTrue(!recipe.matches(new BrewingInput(wrongBottle, reagent)),
                            id + ": accepts unsupported bottle " + bottle);
                }
                brew(helper, input, reagent, output, id);
            }
        }
        helper.succeed();
    }

    private static ItemStack potion(GameTestHelper helper, String id) {
        var potion = helper.getLevel()
                .registryAccess()
                .lookupOrThrow(Registries.POTION)
                .getOrThrow(ResourceKey.create(Registries.POTION, Identifier.parse(id)));
        return PotionContents.createItemStack(Items.POTION, potion);
    }

    private static List<ItemStack> reagents(GameTestHelper helper, Case test) {
        var items = helper.getLevel()
                .registryAccess()
                .lookupOrThrow(Registries.ITEM);
        if (test == Case.GRAVEYARD_RECALL) {
            var tag = items.getOrThrow(TagKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath("gravestone_extended", "graveyard_recall_reagents")));
            var stacks = tag.stream()
                    .map(item -> new ItemStack(item.value()))
                    .toList();
            helper.assertTrue(!stacks.isEmpty(), "Graveyard recall reagent tag is empty");
            return stacks;
        } else {
            var item = items.getOrThrow(ResourceKey.create(Registries.ITEM, Identifier.parse(test.reagent)));
            return List.of(new ItemStack(item.value()));
        }
    }

    private static void brew(GameTestHelper helper, ItemStack input, ItemStack reagent,
            ItemStack expected, Identifier recipeId) {
        var level = helper.getLevel();
        var pos = helper.absolutePos(BlockPos.ZERO);
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(pos, Blocks.BREWING_STAND.defaultBlockState());
        var stand = (BrewingStandBlockEntity) level.getBlockEntity(pos);
        helper.assertTrue(stand != null, "Missing brewing stand");
        for (int slot = 0; slot < 3; slot++) {
            helper.assertTrue(stand.canPlaceItem(slot, input), recipeId + ": bottle slot rejects input");
            stand.setItem(slot, input.copy());
        }
        helper.assertTrue(stand.canPlaceItem(3, reagent), recipeId + ": reagent slot rejects ingredient");
        stand.setItem(3, reagent.copyWithCount(2));
        stand.setItem(4, new ItemStack(Items.BLAZE_POWDER, 2));
        for (int tick = 0; tick < BREWING_TICKS; tick++) {
            BrewingStandBlockEntity.serverTick(level, pos, level.getBlockState(pos), stand);
        }
        for (int slot = 0; slot < 3; slot++) {
            helper.assertTrue(ItemStack.isSameItemSameComponents(stand.getItem(slot), expected)
                    && stand.getItem(slot).getCount() == 1, recipeId + ": wrong brewed bottle in slot " + slot);
        }
        helper.assertTrue(stand.getItem(3).getCount() == 1, recipeId + ": wrong reagent consumption");
        helper.assertTrue(stand.getItem(4).getCount() == 1, recipeId + ": wrong fuel consumption");
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
    }
}
