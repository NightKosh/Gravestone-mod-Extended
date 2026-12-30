package nightkosh.gravestone_extended.tests;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.item.crafting.SmithingTransformRecipe;
import net.minecraft.world.item.enchantment.Enchantments;
import nightkosh.gravestone_extended.core.GSEBlocks;
import nightkosh.gravestone_extended.core.GSEItems;
import nightkosh.gravestone_extended.core.GSEModInfo;
import nightkosh.gravestone_extended.item.IBoneItem;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

final class BoneToolsTest {
    static void check(GameTestHelper helper) {
        checkPair(helper, ItemTags.SWORDS, Items.STONE_SWORD, Items.NETHERITE_SWORD,
                GSEItems.BONE_SWORD.get(), GSEItems.NETHERITE_BONE_SWORD.get(), "pbp", "sbs", " w ");
        checkPair(helper, ItemTags.PICKAXES, Items.STONE_PICKAXE, Items.NETHERITE_PICKAXE,
                GSEItems.BONE_PICKAXE.get(), GSEItems.NETHERITE_BONE_PICKAXE.get(), "bsb", "pwp", "pw ");
        checkPair(helper, ItemTags.AXES, Items.STONE_AXE, Items.NETHERITE_AXE,
                GSEItems.BONE_AXE.get(), GSEItems.NETHERITE_BONE_AXE.get(), "bsp", "bwp", " wp");
        checkPair(helper, ItemTags.SHOVELS, Items.STONE_SHOVEL, Items.NETHERITE_SHOVEL,
                GSEItems.BONE_SHOVEL.get(), GSEItems.NETHERITE_BONE_SHOVEL.get(), "bp", "ws", "w ");
        checkPair(helper, ItemTags.HOES, Items.STONE_HOE, Items.NETHERITE_HOE,
                GSEItems.BONE_HOE.get(), GSEItems.NETHERITE_BONE_HOE.get(), "bs", "pw", "pw");
        helper.succeed();
    }

    private static void checkPair(GameTestHelper helper, TagKey<Item> tag, Item stone, Item netherite,
                                  Item basic, Item upgraded, String... pattern) {
        checkStats(helper, tag, basic, stone, GSEBlocks.BONE_BLOCK.get().asItem());
        checkStats(helper, tag, upgraded, netherite, Items.NETHERITE_INGOT);
        var level = helper.getLevel();
        var ingredients = new ArrayList<ItemStack>();
        for (var row : pattern) {
            for (char key : row.toCharArray()) {
                ingredients.add(switch (key) {
                    case 'b' -> new ItemStack(GSEBlocks.BONE_BLOCK.get());
                    case 's' -> new ItemStack(Items.SKELETON_SKULL);
                    case 'p' -> new ItemStack(GSEBlocks.PILE_OF_BONES.get());
                    case 'w' -> new ItemStack(Items.STICK);
                    default -> ItemStack.EMPTY;
                });
            }
        }
        var grid = CraftingInput.of(pattern[0].length(), pattern.length, ingredients);
        helper.assertTrue(recipe(helper, basic) instanceof ShapedRecipe shaped && shaped.matches(grid, level) &&
                shaped.assemble(grid)
                        .is(basic), "Crafting " + basic);

        var base = new ItemStack(netherite);
        var enchantment = level.registryAccess()
                .getOrThrow(Enchantments.UNBREAKING);
        base.enchant(enchantment, 1);
        base.setDamageValue(12);
        var input = new SmithingRecipeInput(new ItemStack(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE),
                base, new ItemStack(basic));
        if (recipe(helper, upgraded) instanceof SmithingTransformRecipe smithing && smithing.matches(input, level)) {
            var result = smithing.assemble(input);
            helper.assertTrue(result.is(upgraded) && result.getDamageValue() == base.getDamageValue() &&
                    result.getEnchantments()
                            .getLevel(enchantment) == 1, "Upgrade " + upgraded);
        } else {
            helper.fail("Wrong smithing ingredients for " + upgraded);
        }
    }

    private static Recipe<?> recipe(GameTestHelper helper, Item output) {
        var path = BuiltInRegistries.ITEM.getKey(output)
                .getPath();
        var id = Identifier.fromNamespaceAndPath(GSEModInfo.ID, "tools/" + path);
        return helper.getLevel()
                .recipeAccess()
                .byKey(ResourceKey.create(Registries.RECIPE, id))
                .orElseThrow()
                .value();
    }

    private static void checkStats(GameTestHelper helper, TagKey<Item> tag, Item item, Item reference, Item repair) {
        var stack = new ItemStack(item);
        var vanilla = new ItemStack(reference);
        helper.assertTrue(item instanceof IBoneItem && stack.is(tag) && stack.isValidRepairItem(new ItemStack(repair)),
                "Wrong type or repair item for " + item);
        for (var component : List.of(DataComponents.TOOL, DataComponents.WEAPON, DataComponents.BLOCK_TRANSFORMER,
                DataComponents.ATTRIBUTE_MODIFIERS, DataComponents.MAX_DAMAGE, DataComponents.ENCHANTABLE,
                DataComponents.DAMAGE_RESISTANT)) {
            helper.assertTrue(Objects.equals(stack.get(component), vanilla.get(component)), item + " differs in " + component);
        }
    }
}
